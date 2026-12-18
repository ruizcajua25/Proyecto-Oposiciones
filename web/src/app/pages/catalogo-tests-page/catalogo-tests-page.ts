import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { EtiquetaService } from '../../services/etiqueta.service';
import { RealizacionService } from '../../services/realizacion.service';
import { TestService } from '../../services/test.service';
import { Etiqueta } from '../../shared/models/etiqueta.model';
import { EstadisticasPorTest, Test } from '../../shared/models/test.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

export const TAMANO_PAGINA_CATALOGO = 9;

/** TODO (T-26): el listado aún no informa de si hay una realización EN_CURSO; con este campo saldría «Continuar». */
type TestCatalogo = Test & { realizacionEnCursoId?: number | null };

/** Catálogo del usuario: tests activos paginados, con búsqueda por título y filtro por etiqueta. */
@Component({
  imports: [ReactiveFormsModule, DatePipe],
  selector: 'app-catalogo-tests-page',
  templateUrl: './catalogo-tests-page.html',
  styleUrl: './catalogo-tests-page.css',
})
export class CatalogoTestsPage implements OnInit {
  private readonly testService = inject(TestService);
  private readonly etiquetaService = inject(EtiquetaService);
  private readonly realizacionService = inject(RealizacionService);
  private readonly router = inject(Router);

  protected readonly filtros = new FormGroup({
    nombre: new FormControl('', { nonNullable: true }),
    etiquetaId: new FormControl<number | null>(null),
  });

  protected readonly tests = signal<TestCatalogo[]>([]);
  protected readonly etiquetas = signal<Etiqueta[]>([]);
  protected readonly pagina = signal(0);
  protected readonly estadisticas = signal<Record<number, EstadisticasPorTest>>({});
  protected readonly totalPaginas = signal(0);
  protected readonly totalElementos = signal(0);
  protected readonly cargando = signal(false);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly iniciandoId = signal<number | null>(null);
  protected readonly errorAccion = signal<string | null>(null);
  protected readonly avisoNavegacion = signal<string | null>(
    (history.state as { aviso?: string } | null)?.aviso ?? null,
  );

  protected readonly vacio = computed(
    () => !this.cargando() && !this.errorCarga() && this.tests().length === 0,
  );
  protected readonly hayAnterior = computed(() => this.pagina() > 0);
  protected readonly haySiguiente = computed(() => this.pagina() + 1 < this.totalPaginas());

  ngOnInit(): void {
    this.etiquetaService.listar().subscribe({ next: (e) => this.etiquetas.set(e), error: () => {} });
    this.cargar(0);
    this.testService.estadisticasPorTest().subscribe({
      next: (lista) => {
        const mapa: Record<number, EstadisticasPorTest> = {};
        for (const e of lista) {
          mapa[e.testId] = e;
        }
        this.estadisticas.set(mapa);
      },
      error: () => {},
    });
  }

  protected formatearTiempo(segundos: number | null): string {
    if (segundos == null) return '—';
    const min = Math.floor(segundos / 60);
    const seg = segundos % 60;
    return min > 0 ? `${min}m ${seg}s` : `${seg}s`;
  }

  protected numero(indice: number): string {
    return String(this.pagina() * TAMANO_PAGINA_CATALOGO + indice + 1).padStart(2, '0');
  }

  protected buscar(): void {
    this.cargar(0);
  }

  protected cargar(pagina = this.pagina()): void {
    const { nombre, etiquetaId } = this.filtros.getRawValue();
    this.cargando.set(true);
    this.errorCarga.set(null);
    this.testService
      .listar({ nombre, etiquetaId, page: pagina, size: TAMANO_PAGINA_CATALOGO })
      .subscribe({
        next: (respuesta) => {
          this.tests.set(respuesta.content);
          this.pagina.set(respuesta.page.number);
          this.totalPaginas.set(respuesta.page.totalPages);
          this.totalElementos.set(respuesta.page.totalElements);
          this.cargando.set(false);
        },
        error: (error: unknown) => {
          this.errorCarga.set(mensajeErrorHttp(error));
          this.cargando.set(false);
        },
      });
  }

  /** Inicia (o retoma) la realización y abre la pantalla de respuestas con ella en el estado del router. */
  protected iniciar(test: TestCatalogo): void {
    if (this.iniciandoId() !== null) {
      return;
    }
    this.errorAccion.set(null);
    this.iniciandoId.set(test.id);
    this.realizacionService.iniciar(test.id).subscribe({
      next: (realizacion) => {
        this.iniciandoId.set(null);
        this.router.navigate(['/realizaciones', realizacion.id], { state: { realizacion } });
      },
      error: (error: unknown) => {
        this.iniciandoId.set(null);
        // 409: test inactivo o sin preguntas (el detalle lo explica el backend).
        this.errorAccion.set(mensajeErrorHttp(error));
      },
    });
  }
}
