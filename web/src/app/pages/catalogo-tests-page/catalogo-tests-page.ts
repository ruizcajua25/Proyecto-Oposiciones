import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { EtiquetaService } from '../../services/etiqueta.service';
import { RealizacionService } from '../../services/realizacion.service';
import { ModoRealizacion } from '../../shared/models/realizacion.model';
import { TestService } from '../../services/test.service';
import { Etiqueta } from '../../shared/models/etiqueta.model';
import { EstadisticasPorTest, FiltroTests, Test } from '../../shared/models/test.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { catchError, filter, of, Subject, switchMap } from 'rxjs';
import { textoDeBusqueda } from '../../shared/utils/busqueda-dinamica';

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

  /** Texto del buscador en este momento, para mostrar u ocultar el botón de limpiar. */
  protected readonly textoBusqueda = toSignal(this.filtros.controls.nombre.valueChanges, {
    initialValue: this.filtros.controls.nombre.value,
  });

  /** Cada carga pasa por aquí: `switchMap` descarta la respuesta de la petición anterior. */
  private readonly peticiones = new Subject<FiltroTests>();
  /** Último texto (recortado) con el que se consultó, para no repetir la misma petición. */
  private textoAplicado = '';

  protected readonly tests = signal<TestCatalogo[]>([]);
  protected readonly etiquetas = signal<Etiqueta[]>([]);
  protected readonly pagina = signal(0);
  protected readonly estadisticas = signal<Record<number, EstadisticasPorTest>>({});
  protected readonly totalPaginas = signal(0);
  protected readonly totalElementos = signal(0);
  protected readonly cargando = signal(false);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly iniciandoId = signal<number | null>(null);
  protected readonly modosSeleccionados = signal<Record<number, ModoRealizacion>>({});

  protected modoDe(testId: number): ModoRealizacion {
    return this.modosSeleccionados()[testId] ?? 'PRACTICA';
  }

  protected cambiarModo(testId: number, modo: ModoRealizacion): void {
    this.modosSeleccionados.update((actual) => ({ ...actual, [testId]: modo }));
  }
  protected readonly errorAccion = signal<string | null>(null);
  protected readonly avisoNavegacion = signal<string | null>(
    (history.state as { aviso?: string } | null)?.aviso ?? null,
  );

  protected readonly vacio = computed(
    () => !this.cargando() && !this.errorCarga() && this.tests().length === 0,
  );
  protected readonly hayAnterior = computed(() => this.pagina() > 0);
  protected readonly haySiguiente = computed(() => this.pagina() + 1 < this.totalPaginas());

constructor() {
    this.peticiones
      .pipe(
        switchMap((filtro) =>
          this.testService.listar(filtro).pipe(
            catchError((error: unknown) => {
              this.errorCarga.set(mensajeErrorHttp(error));
              this.cargando.set(false);
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((respuesta) => {
        if (!respuesta) {
          return;
        }
        this.tests.set(respuesta.content);
        this.pagina.set(respuesta.page.number);
        this.totalPaginas.set(respuesta.page.totalPages);
        this.totalElementos.set(respuesta.page.totalElements);
        this.cargando.set(false);
      });

    // Búsqueda dinámica. Si Enter o «Limpiar» ya cargaron este texto, no se vuelve a pedir.
    textoDeBusqueda(this.filtros.controls.nombre)
      .pipe(
        filter((texto) => texto !== this.textoAplicado),
        takeUntilDestroyed(),
      )
      .subscribe(() => this.buscar());
  }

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

  protected limpiarBusqueda(): void {
    this.filtros.controls.nombre.setValue('');
    this.buscar();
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
    const modo = this.modoDe(test.id);
    this.realizacionService.iniciar(test.id, modo).subscribe({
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
