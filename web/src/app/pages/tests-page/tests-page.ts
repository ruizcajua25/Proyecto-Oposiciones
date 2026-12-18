import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal, TemplateRef, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { AuthService } from '../../core/services/auth.service';
import { EtiquetaService } from '../../services/etiqueta.service';
import { RealizacionService } from '../../services/realizacion.service';
import { TestService } from '../../services/test.service';
import { Etiqueta } from '../../shared/models/etiqueta.model';
import { FiltroTests, Test, TestEstado } from '../../shared/models/test.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';
import { catchError, filter, of, Subject, switchMap } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { textoDeBusqueda } from '../../shared/utils/busqueda-dinamica';

export const TAMANO_PAGINA = 10;

/**
 * Gestión de tests: tabla paginada con filtros por nombre, etiqueta y estado. El ADMIN además crea,
 * edita y elimina (con confirmación en un modal); el USER solo consulta los activos.
 *
 * En la interfaz, «Publicado» = test activo y «Borrador» = test inactivo. Eliminar es un borrado
 * lógico: el test pasa a borrador y deja de verse para los usuarios.
 */
@Component({
  imports: [ReactiveFormsModule, RouterLink, DatePipe],
  selector: 'app-tests-page',
  templateUrl: './tests-page.html',
})
export class TestsPage implements OnInit {
  private readonly testService = inject(TestService);
  private readonly etiquetaService = inject(EtiquetaService);
  private readonly realizacionService = inject(RealizacionService);
  private readonly router = inject(Router);
  private readonly modales = inject(NgbModal);
  protected readonly esAdmin = inject(AuthService).esAdmin;

  private readonly plantillaEliminar = viewChild.required<TemplateRef<unknown>>('eliminar');

  protected readonly filtros = new FormGroup({
    nombre: new FormControl('', { nonNullable: true }),
    etiquetaId: new FormControl<number | null>(null),
    estado: new FormControl<'todos' | 'activos' | 'inactivos'>('todos', { nonNullable: true }),
  });

    /** Cada carga pasa por aquí: `switchMap` descarta la respuesta de la petición anterior. */
  private readonly peticiones = new Subject<FiltroTests>();
  /** Último texto (recortado) con el que se consultó, para no repetir la misma petición. */
  private textoAplicado = '';

  protected readonly tamanoPagina = TAMANO_PAGINA;
  protected readonly tests = signal<Test[]>([]);
  protected readonly etiquetas = signal<Etiqueta[]>([]);
  protected readonly estado = signal<TestEstado | null>(null);
  protected readonly pagina = signal(0);
  protected readonly totalPaginas = signal(0);
  protected readonly totalElementos = signal(0);

  protected readonly cargando = signal(false);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly testAEliminar = signal<Test | null>(null);
  protected readonly borrandoId = signal<number | null>(null);
  protected readonly iniciandoId = signal<number | null>(null);
  protected readonly exito = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);

  protected readonly vacio = computed(
    () => !this.cargando() && !this.errorCarga() && this.tests().length === 0,
  );
  protected readonly hayAnterior = computed(() => this.pagina() > 0);
  protected readonly haySiguiente = computed(() => this.pagina() + 1 < this.totalPaginas());
  protected readonly desde = computed(() => this.pagina() * TAMANO_PAGINA + 1);
  protected readonly hasta = computed(() => this.pagina() * TAMANO_PAGINA + this.tests().length);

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
    // Un fallo al cargar etiquetas o el recuento solo deja sin opciones el filtro o el resumen.
    this.etiquetaService.listar().subscribe({ next: (e) => this.etiquetas.set(e), error: () => {} });
    this.cargarEstado();
    this.cargar();
  }

  protected buscar(): void {
    this.cargar(0);
  }

  protected limpiarFiltros(): void {
    this.filtros.reset();
    this.cargar(0);
  }

  protected irA(pagina: number): void {
    this.cargar(pagina);
  }

  /** Posición del test en el listado completo, para la columna «01», «02»… */
  protected numero(indice: number): string {
    return String(this.pagina() * TAMANO_PAGINA + indice + 1).padStart(2, '0');
  }

  protected cargar(pagina = this.pagina()): void {
    const { nombre, etiquetaId, estado } = this.filtros.getRawValue();
    this.cargando.set(true);
    this.errorCarga.set(null);
    this.testService
      .listar({
        nombre,
        etiquetaId,
        // Solo el ADMIN puede filtrar por estado; para el resto el backend ya devuelve activos.
        activo: this.esAdmin() && estado !== 'todos' ? estado === 'activos' : null,
        page: pagina,
        size: TAMANO_PAGINA,
      })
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

  private cargarEstado(): void {
    if (!this.esAdmin()) {
      return;
    }
    this.testService.estado().subscribe({ next: (e) => this.estado.set(e), error: () => {} });
  }

  /** Inicia o recupera la realización EN_CURSO del usuario (RN-10), igual que el catálogo. */
  protected iniciar(test: Test): void {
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

  protected pedirConfirmacion(test: Test): void {
    this.exito.set(null);
    this.errorAccion.set(null);
    this.testAEliminar.set(test);
    this.modales
      .open(this.plantillaEliminar(), { centered: true, ariaLabelledBy: 'eliminar-titulo' })
      .result.then(
        () => this.borrar(test),
        () => this.testAEliminar.set(null),
      );
  }

  private borrar(test: Test): void {
    if (this.borrandoId() !== null) {
      return;
    }
    this.borrandoId.set(test.id);
    this.testService.eliminar(test.id).subscribe({
      next: () => {
        this.borrandoId.set(null);
        this.testAEliminar.set(null);
        this.exito.set(`Test «${test.nombre}» eliminado: ya no está disponible para los usuarios.`);
        this.cargarEstado();
        this.recargarTrasBorrar();
      },
      error: (error: unknown) => {
        this.borrandoId.set(null);
        this.testAEliminar.set(null);
        this.errorAccion.set(mensajeErrorHttp(error));
        this.cargar();
      },
    });
  }

  /** Si se vació la última página, retrocede una para no quedarse en una página sin datos. */
  private recargarTrasBorrar(): void {
    const quedaVacia = this.tests().length === 1 && this.pagina() > 0;
    this.cargar(quedaVacia ? this.pagina() - 1 : this.pagina());
  }
}