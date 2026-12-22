import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormArray,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, debounceTime, distinctUntilChanged, EMPTY, map, Subject, switchMap } from 'rxjs';
import { TestComposicionService } from '../../services/test-composicion.service';
import { PreguntaBanco, TestComposicion } from '../../shared/models/test-composicion.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

export const PUNTUACION_MIN = 0.01;
export const PUNTUACION_MAX = 999.99;
/** Lo que suman o restan los botones − y +. */
export const PASO = 0.5;

function dosDecimales(control: AbstractControl<number | null>): ValidationErrors | null {
  const centimos = (control.value ?? 0) * 100;
  return Math.abs(centimos - Math.round(centimos)) > 1e-6 ? { decimales: true } : null;
}

type FilaPregunta = FormGroup<{
  preguntaId: FormControl<number>;
  enunciado: FormControl<string>;
  puntuacion: FormControl<number | null>;
}>;

function crearFila(preguntaId: number, enunciado: string, puntuacion: number): FilaPregunta {
  return new FormGroup({
    preguntaId: new FormControl(preguntaId, { nonNullable: true }),
    enunciado: new FormControl(enunciado, { nonNullable: true }),
    puntuacion: new FormControl<number | null>(puntuacion, [
      Validators.required,
      Validators.min(PUNTUACION_MIN),
      Validators.max(PUNTUACION_MAX),
      dosDecimales,
    ]),
  });
}

/** Qué preguntas tiene un test, con qué puntuación y en qué orden (solo ADMIN). */
@Component({
  imports: [ReactiveFormsModule, RouterLink, DecimalPipe],
  selector: 'app-test-preguntas-page',
  templateUrl: './test-preguntas.html',
  styleUrl: './test-preguntas.css',
})
export class TestPreguntasPage implements OnInit {
  private readonly servicio = inject(TestComposicionService);

  /** Id de la ruta (`withComponentInputBinding`). */
  readonly id = input.required<string>();

  protected readonly form = new FormGroup({ preguntas: new FormArray<FilaPregunta>([]) });
  protected readonly filas = this.form.controls.preguntas;
  private readonly cambios = toSignal(this.filas.valueChanges);

  protected readonly busqueda = new FormControl('', { nonNullable: true });

  /** Páginas del banco cargadas hasta ahora para la búsqueda actual. */
  private readonly banco = signal<PreguntaBanco[]>([]);
  private paginaBanco = 0;
  protected readonly bancoHayMas = signal(false);
  protected readonly bancoCargando = signal(false);
  protected readonly bancoError = signal<string | null>(null);
  private readonly peticionesBanco = new Subject<{ texto: string; pagina: number }>();
  protected readonly nombreTest = signal('');
  protected readonly bloqueado = signal(false);
  protected readonly bancoAbierto = signal(false);
  protected readonly cargando = signal(true);
  protected readonly guardando = signal(false);
  protected readonly modificado = signal(false);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly errorGuardado = signal<string | null>(null);
  protected readonly exito = signal(false);

  /** Suma en céntimos para no arrastrar errores de coma flotante. */
  protected readonly total = computed(() => {
    this.cambios();
    const centimos = this.filas
      .getRawValue()
      .reduce((suma, fila) => suma + Math.round((fila.puntuacion ?? 0) * 100), 0);
    return centimos / 100;
  });

  protected readonly numeroPreguntas = computed(() => {
    this.cambios();
    return this.filas.length;
  });

  /** Preguntas cargadas del banco que aún no están en el test (la búsqueda la filtra la API). */
  protected readonly disponibles = computed(() => {
    this.cambios();
    const usadas = new Set(this.filas.getRawValue().map((fila) => fila.preguntaId));
    return this.banco().filter((p) => !usadas.has(p.id));
  });

  constructor() {
    // switchMap: si llega otra búsqueda, se descarta la respuesta de la anterior.
    this.peticionesBanco
      .pipe(
        switchMap(({ texto, pagina }) =>
          this.servicio.listarPreguntasDisponibles(texto, pagina).pipe(
            map((resultado) => ({ resultado, pagina })),
            catchError((error: unknown) => {
              this.bancoError.set(mensajeErrorHttp(error));
              this.bancoCargando.set(false);
              return EMPTY;
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe(({ resultado, pagina }) => {
        this.paginaBanco = pagina;
        this.banco.update((actuales) =>
          pagina === 0 ? resultado.preguntas : [...actuales, ...resultado.preguntas],
        );
        this.bancoHayMas.set(resultado.hayMas);
        this.bancoCargando.set(false);
      });

    this.busqueda.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed())
      .subscribe((texto) => this.pedirBanco(texto, 0));
  }

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.errorCarga.set(null);
    this.servicio.obtener(Number(this.id())).subscribe({
      next: (composicion) => {
        this.pintar(composicion);
        this.cargando.set(false);
        this.pedirBanco(this.busqueda.value, 0);
      },
      error: (error: unknown) => {
        this.errorCarga.set(mensajeErrorHttp(error));
        this.cargando.set(false);
      },
    });
  }

  protected cargarMasBanco(): void {
    if (!this.bancoCargando()) {
      this.pedirBanco(this.busqueda.value, this.paginaBanco + 1);
    }
  }

  protected reintentarBanco(): void {
    this.pedirBanco(this.busqueda.value, this.banco().length === 0 ? 0 : this.paginaBanco + 1);
  }

  private pedirBanco(texto: string, pagina: number): void {
    this.bancoCargando.set(true);
    this.bancoError.set(null);
    this.peticionesBanco.next({ texto, pagina });
  }

  protected agregar(pregunta: PreguntaBanco): void {
    if (this.noEditable()) {
      return;
    }
    this.filas.push(crearFila(pregunta.id, pregunta.enunciado, 1));
    this.marcarModificado();
  }

  protected quitar(indice: number): void {
    if (this.noEditable()) {
      return;
    }
    this.filas.removeAt(indice);
    this.marcarModificado();
  }

  /** El orden es la posición en el FormArray, así que siempre queda 1..N. */
  protected mover(indice: number, salto: -1 | 1): void {
    const destino = indice + salto;
    if (this.noEditable() || destino < 0 || destino >= this.filas.length) {
      return;
    }
    const fila = this.filas.at(indice);
    this.filas.removeAt(indice);
    this.filas.insert(destino, fila);
    this.marcarModificado();
  }

  protected ajustar(fila: FilaPregunta, salto: number): void {
    const control = fila.controls.puntuacion;
    const nueva = Math.round(((control.value ?? 0) + salto) * 100) / 100;
    if (this.noEditable() || nueva < PUNTUACION_MIN || nueva > PUNTUACION_MAX) {
      return;
    }
    control.setValue(nueva);
    this.marcarModificado();
  }

  protected puedeRestar(fila: FilaPregunta): boolean {
    return (fila.controls.puntuacion.value ?? 0) - PASO >= PUNTUACION_MIN;
  }

  protected marcarModificado(): void {
    this.modificado.set(true);
    this.exito.set(false);
  }

  protected numero(indice: number): string {
    return String(indice + 1).padStart(2, '0');
  }

  protected guardar(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.noEditable()) {
      return;
    }
    const preguntas = this.filas.getRawValue().map((fila, i) => ({
      preguntaId: fila.preguntaId,
      puntuacion: fila.puntuacion!,
      orden: i + 1,
    }));

    this.guardando.set(true);
    this.errorGuardado.set(null);
    this.exito.set(false);
    this.servicio.guardar(Number(this.id()), preguntas).subscribe({
      next: (composicion) => {
        this.pintar(composicion);
        this.guardando.set(false);
        this.exito.set(true);
      },
      error: (error: unknown) => {
        this.guardando.set(false);
        this.errorGuardado.set(mensajeErrorHttp(error));
        if (error instanceof HttpErrorResponse && error.status === 409) {
          this.comprobarBloqueo();
        }
      },
    });
  }

  private noEditable(): boolean {
    return this.bloqueado() || this.guardando();
  }

  /** Tras un 409: si el test ha quedado bloqueado, se muestra lo que hay realmente guardado. */
  private comprobarBloqueo(): void {
    this.servicio.obtener(Number(this.id())).subscribe({
      next: (composicion) => {
        if (composicion.bloqueado) {
          this.pintar(composicion);
        }
      },
      // Ya se está mostrando el error del guardado.
      error: () => undefined,
    });
  }

  private pintar(composicion: TestComposicion): void {
    this.nombreTest.set(composicion.nombreTest);
    this.bloqueado.set(composicion.bloqueado);
    this.form.enable();
    this.filas.clear();
    for (const p of composicion.preguntas) {
      this.filas.push(crearFila(p.preguntaId, p.enunciado, p.puntuacion));
    }
    if (composicion.bloqueado) {
      this.form.disable();
      this.bancoAbierto.set(false);
    }
    this.modificado.set(false);
  }
}
