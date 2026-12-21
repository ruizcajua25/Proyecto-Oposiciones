import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { filter } from 'rxjs';
import { PreguntaResponse } from '../../core/models/pregunta.model/pregunta.model';
import { OrdenPreguntas, PreguntaService } from '../../core/services/pregunta.service';
import { textoDeBusqueda } from '../../shared/utils/busqueda-dinamica';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

const TAMANO_PAGINA = 10;

@Component({
  imports: [DatePipe, ReactiveFormsModule, RouterLink],
  selector: 'app-preguntas-page',
  templateUrl: './preguntas-page.html',
  styleUrl: './preguntas-page.css',
})
export class PreguntasPage implements OnInit {
  private readonly preguntaService = inject(PreguntaService);

  protected readonly filtros = new FormGroup({
    texto: new FormControl('', { nonNullable: true }),
    desde: new FormControl('', { nonNullable: true }),
    hasta: new FormControl('', { nonNullable: true }),
    orden: new FormControl<OrdenPreguntas>('antiguas', { nonNullable: true }),
  });
  /** Último texto (recortado) con el que se consultó, para no repetir la misma petición. */
  private textoAplicado = '';

  protected readonly preguntas = signal<PreguntaResponse[]>([]);
  protected readonly pagina = signal(0);
  protected readonly totalPaginas = signal(0);
  protected readonly totalElementos = signal(0);
  protected readonly cargando = signal(false);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);
  protected readonly confirmandoId = signal<number | null>(null);
  protected readonly borrandoId = signal<number | null>(null);

  protected readonly vacio = computed(
    () => !this.cargando() && !this.errorCarga() && this.preguntas().length === 0,
  );
  protected readonly hayAnterior = computed(() => this.pagina() > 0);
  protected readonly haySiguiente = computed(() => this.pagina() + 1 < this.totalPaginas());
  protected readonly desde = computed(
    () => (this.totalElementos() === 0 ? 0 : this.pagina() * TAMANO_PAGINA + 1),
  );
  protected readonly hasta = computed(() => this.pagina() * TAMANO_PAGINA + this.preguntas().length);

  /** Hay algún filtro activo (distinto del estado inicial). */
  protected readonly hayFiltros = signal(false);
  /** Las fechas son incoherentes: «desde» es posterior a «hasta». */
  protected readonly fechasInvalidas = signal(false);

  constructor() {
    // Búsqueda dinámica. Si Enter o «Limpiar» ya cargaron este texto, no se vuelve a pedir.
    textoDeBusqueda(this.filtros.controls.texto)
      .pipe(
        filter((texto) => texto !== this.textoAplicado),
        takeUntilDestroyed(),
      )
      .subscribe(() => this.buscar());
  }

  ngOnInit(): void {
    this.cargar();
  }

  protected buscar(): void {
    this.cargar(0);
  }

  protected limpiarFiltros(): void {
    this.filtros.reset();
    this.cargar(0);
  }

  protected cargar(pagina = this.pagina()): void {
    const { texto, desde, hasta, orden } = this.filtros.getRawValue();
    this.textoAplicado = texto.trim();
    this.hayFiltros.set(this.textoAplicado !== '' || desde !== '' || hasta !== '');
    const incoherentes = desde !== '' && hasta !== '' && desde > hasta;
    this.fechasInvalidas.set(incoherentes);
    if (incoherentes) {
      return;
    }
    this.cargando.set(true);
    this.errorCarga.set(null);
    this.preguntaService
      .listar({
        texto: this.textoAplicado,
        desde: desde || null,
        hasta: hasta || null,
        orden,
        page: pagina,
        size: TAMANO_PAGINA,
      })
      .subscribe({
      next: (respuesta) => {
        this.preguntas.set(respuesta.content);
        this.pagina.set(respuesta.number);
        this.totalPaginas.set(respuesta.totalPages);
        this.totalElementos.set(respuesta.totalElements);
        this.cargando.set(false);
      },
      error: (error: unknown) => {
        this.errorCarga.set(mensajeErrorHttp(error));
        this.cargando.set(false);
      },
    });
  }

  protected pedirConfirmacion(pregunta: PreguntaResponse): void {
    this.errorAccion.set(null);
    this.confirmandoId.set(pregunta.id);
  }

  protected cancelarConfirmacion(): void {
    this.confirmandoId.set(null);
  }

  protected borrar(pregunta: PreguntaResponse): void {
    if (this.borrandoId() !== null) {
      return;
    }
    this.borrandoId.set(pregunta.id);
    this.preguntaService.eliminar(pregunta.id).subscribe({
      next: () => {
        this.borrandoId.set(null);
        this.confirmandoId.set(null);
        const paginaSiguiente = this.preguntas().length === 1 && this.pagina() > 0;
        this.cargar(paginaSiguiente ? this.pagina() - 1 : this.pagina());
      },
      error: (error: unknown) => {
        this.borrandoId.set(null);
        this.confirmandoId.set(null);
        this.errorAccion.set(mensajeErrorHttp(error));
      },
    });
  }
}