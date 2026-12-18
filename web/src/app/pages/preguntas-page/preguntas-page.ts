import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PreguntaResponse } from '../../core/models/pregunta.model/pregunta.model';
import { PreguntaService } from '../../core/services/pregunta.service';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

const TAMANO_PAGINA = 10;

@Component({
  imports: [DatePipe, RouterLink],
  selector: 'app-preguntas-page',
  templateUrl: './preguntas-page.html',
  styleUrl: './preguntas-page.css',
})
export class PreguntasPage implements OnInit {
  private readonly preguntaService = inject(PreguntaService);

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

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(pagina = this.pagina()): void {
    this.cargando.set(true);
    this.errorCarga.set(null);
    this.preguntaService.listar(pagina, TAMANO_PAGINA).subscribe({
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