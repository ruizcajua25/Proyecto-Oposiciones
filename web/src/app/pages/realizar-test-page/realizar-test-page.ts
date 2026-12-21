import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  computed,
  DestroyRef,
  inject,
  input,
  OnInit,
  signal,
  TemplateRef,
  viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { RealizacionService } from '../../services/realizacion.service';
import {
  ComprobarPreguntaResponse,
  FinalizarRealizacionRequest,
  PreguntaRealizacion,
  RealizacionIniciada,
} from '../../shared/models/realizacion.model';
import { barajar } from '../../shared/utils/barajar';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

/**
 * Pantalla de respuestas. La realización se valida y recupera siempre desde la API para evitar
 * reanudar datos obsoletos. Las selecciones viven en un FormGroup (un control por pregunta):
 * radio → FormControl<number | null>; casillas → FormGroup de booleanos por respuesta.
 */
@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-realizar-test-page',
  templateUrl: './realizar-test-page.html',
  styleUrl: './realizar-test-page.css',
})
export class RealizarTestPage implements OnInit {
  /** Id de la realización (parámetro de ruta, llega como input por withComponentInputBinding). */
  readonly id = input.required<string>();

  private readonly servicio = inject(RealizacionService);
  private readonly router = inject(Router);
  private readonly modales = inject(NgbModal);
  private readonly destroyRef = inject(DestroyRef);

  private readonly plantillaSalida = viewChild.required<TemplateRef<unknown>>('salida');
  private readonly plantillaEntrega = viewChild.required<TemplateRef<unknown>>('entrega');

  protected readonly form = new FormGroup<Record<string, AbstractControl>>({});
  protected readonly realizacion = signal<RealizacionIniciada | null>(null);
  protected readonly actual = signal(0);
  protected readonly cargando = signal(true);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly enviando = signal(false);
  protected readonly errorEnvio = signal<string | null>(null);
  /** Orden aleatorio de preguntas y respuestas (solo en pantalla: la corrección usa ids). */
  protected readonly aleatorio = signal(false);

  /** Feedback inmediato por preguntaId (solo en modo PRACTICA). */
  protected readonly comprobaciones = signal<Record<number, ComprobarPreguntaResponse>>({});
  protected readonly comprobandoId = signal<number | null>(null);

  /** Segundos restantes del cronómetro en modo SIMULACRO. */
  protected readonly segundosRestantes = signal<number | null>(null);
  private temporizador: ReturnType<typeof setInterval> | null = null;

  /** Preguntas y respuestas en el orden definido por el test. */
  private ordenOriginal: PreguntaRealizacion[] = [];

  /** Los controles no son signals: este contador hace que los computed se recalculen al marcar. */
  private readonly cambios = signal(0);

  protected readonly preguntas = computed(() => this.realizacion()?.preguntas ?? []);
  protected readonly pregunta = computed(() => this.preguntas()[this.actual()] ?? null);
  protected readonly esUltima = computed(() => this.actual() === this.preguntas().length - 1);
  protected readonly esPractica = computed(() => this.realizacion()?.modo === 'PRACTICA');
  protected readonly esSimulacro = computed(() => this.realizacion()?.modo === 'SIMULACRO');
  protected readonly respondidas = computed(() => {
    this.cambios();
    return this.preguntas().map((p) => this.seleccionadas(p).length > 0);
  });
  protected readonly totalRespondidas = computed(() => this.respondidas().filter(Boolean).length);
  protected readonly sinResponder = computed(() => this.preguntas().length - this.totalRespondidas());
  protected readonly progreso = computed(() =>
    this.preguntas().length ? (this.totalRespondidas() / this.preguntas().length) * 100 : 0,
  );
  protected readonly tiempoFormateado = computed(() => {
    const total = this.segundosRestantes();
    if (total === null) return '';
    const min = Math.floor(total / 60);
    const seg = total % 60;
    return `${String(min).padStart(2, '0')}:${String(seg).padStart(2, '0')}`;
  });
  protected readonly comprobacionActual = computed(() => {
    const p = this.pregunta();
    return p ? this.comprobaciones()[p.id] ?? null : null;
  });

  ngOnInit(): void {
    this.destroyRef.onDestroy(() => this.detenerTemporizador());

    // La API valida siempre el estado actual: history.state puede estar obsoleto tras finalizar.
    this.servicio.obtenerEnCurso(Number(this.id())).subscribe({
      next: (r) => this.montar(r),
      error: (error: unknown) => {
        this.cargando.set(false);
        if (error instanceof HttpErrorResponse && error.status === 409) {
          this.router.navigate(['/realizaciones', this.id(), 'resultado'], {
            state: { aviso: 'Esta realización ya está finalizada. Aquí puedes consultar su resultado.' },
          });
          return;
        }
        if (error instanceof HttpErrorResponse && (error.status === 404 || error.status === 400)) {
          this.router.navigate(['/catalogo'], {
            state: { aviso: 'La realización no existe o no está disponible para tu usuario. Elige un test para continuar.' },
          });
          return;
        }
        this.errorCarga.set(mensajeErrorHttp(error));
      },
    });
  }

  protected clave(id: number): string {
    return `p${id}`;
  }

  protected clavePregunta(id: number): string {
    return `r${id}`;
  }

  protected letra(indice: number): string {
    return String.fromCharCode(65 + indice);
  }

  protected ir(indice: number): void {
    if (indice >= 0 && indice < this.preguntas().length) {
      this.actual.set(indice);
    }
  }

  protected esOpcionCorrecta(preguntaId: number, opcionId: number): boolean {
    const comp = this.comprobaciones()[preguntaId];
    return !!comp && comp.respuestasCorrectas.includes(opcionId);
  }

  protected esOpcionFallada(p: PreguntaRealizacion, opcionId: number): boolean {
    const comp = this.comprobaciones()[p.id];
    if (!comp) return false;
    return this.seleccionadas(p).includes(opcionId) && !comp.respuestasCorrectas.includes(opcionId);
  }

  protected comprobarActual(): void {
    const realizacion = this.realizacion();
    const p = this.pregunta();
    if (!realizacion || !p || !this.esPractica() || this.comprobaciones()[p.id] || this.comprobandoId() !== null) {
      return;
    }
    const seleccionadas = this.seleccionadas(p);
    if (seleccionadas.length === 0) {
      return;
    }

    this.comprobandoId.set(p.id);
    this.errorEnvio.set(null);
    this.servicio
      .comprobarPregunta(realizacion.id, { preguntaId: p.id, respuestaIds: seleccionadas })
      .subscribe({
        next: (res) => {
          this.comprobaciones.update((actual) => ({ ...actual, [p.id]: res }));
          this.form.get(this.clave(p.id))?.disable({ emitEvent: false });
          this.comprobandoId.set(null);
        },
        error: (error: unknown) => {
          this.comprobandoId.set(null);
          this.errorEnvio.set(mensajeErrorHttp(error));
        },
      });
  }

  /** Salir: si hay respuestas se pide confirmación porque no se guardan (modal 02a). */
  protected volver(): void {
    if (this.totalRespondidas() === 0) {
      this.router.navigate(['/catalogo']);
      return;
    }
    this.modales
      .open(this.plantillaSalida(), { centered: true, ariaLabelledBy: 'salida-titulo' })
      .result.then(
        () => this.router.navigate(['/catalogo']),
        () => {},
      );
  }

  /** Entregar: modal 02b con el aviso de preguntas sin responder. */
  protected pedirEntrega(): void {
    if (this.enviando()) {
      return;
    }
    this.errorEnvio.set(null);
    this.modales
      .open(this.plantillaEntrega(), { centered: true, ariaLabelledBy: 'entrega-titulo' })
      .result.then(
        () => this.enviar(),
        () => {},
      );
  }

  private enviar(): void {
    const realizacion = this.realizacion();
    if (!realizacion || this.enviando()) {
      return;
    }
    this.detenerTemporizador();
    const cuerpo: FinalizarRealizacionRequest = {
      respuestas: realizacion.preguntas.map((p) => ({
        preguntaId: p.id,
        respuestaIds: this.seleccionadas(p),
      })),
    };
    this.enviando.set(true);
    this.servicio.finalizar(realizacion.id, cuerpo).subscribe({
      next: (resultado) => {
        this.enviando.set(false);
        this.router.navigate(['/realizaciones', resultado.id, 'resultado']);
      },
      error: (error: unknown) => {
        this.enviando.set(false);
        this.errorEnvio.set(mensajeErrorHttp(error));
      },
    });
  }

  private iniciarTemporizador(realizacion: RealizacionIniciada): void {
    this.detenerTemporizador();
    if (realizacion.modo !== 'SIMULACRO' || !realizacion.tiempoLimiteSegundos) {
      return;
    }
    const inicioMs = new Date(realizacion.fechaInicio).getTime();
    const limiteMs = inicioMs + realizacion.tiempoLimiteSegundos * 1000;

    const actualizar = () => {
      const restantes = Math.max(0, Math.ceil((limiteMs - Date.now()) / 1000));
      this.segundosRestantes.set(restantes);
      if (restantes <= 0) {
        this.detenerTemporizador();
        this.modales.dismissAll();
        this.enviar();
      }
    };

    actualizar();
    if ((this.segundosRestantes() ?? 0) > 0) {
      this.temporizador = setInterval(actualizar, 1000);
    }
  }

  private detenerTemporizador(): void {
    if (this.temporizador !== null) {
      clearInterval(this.temporizador);
      this.temporizador = null;
    }
  }

  private montar(realizacion: RealizacionIniciada): void {
    if (realizacion.estado === 'FINALIZADA') {
      this.router.navigate(['/realizaciones', realizacion.id, 'resultado']);
      return;
    }
    const preguntas = [...realizacion.preguntas]
      .sort((a, b) => a.orden - b.orden)
      .map((p) => ({ ...p, opciones: [...p.opciones].sort((a, b) => a.orden - b.orden) }));
    this.ordenOriginal = preguntas;

    for (const p of preguntas) {
      if (p.multiple) {
        const grupo = new FormGroup<Record<string, FormControl<boolean>>>({});
        for (const r of p.opciones) {
          grupo.addControl(this.clavePregunta(r.id), new FormControl(false, { nonNullable: true }));
        }
        this.form.addControl(this.clave(p.id), grupo);
      } else {
        this.form.addControl(this.clave(p.id), new FormControl<number | null>(null));
      }
    }
    this.form.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.cambios.update((n) => n + 1));

    this.realizacion.set({ ...realizacion, preguntas });
    this.cargando.set(false);
    this.iniciarTemporizador(realizacion);
  }

  /** Activa o desactiva el orden aleatorio; las respuestas ya marcadas se conservan (van por id). */
  protected alternarAleatorio(): void {
    const activar = !this.aleatorio();
    this.aleatorio.set(activar);
    const realizacion = this.realizacion();
    if (!realizacion) {
      return;
    }
    const preguntas = activar
      ? barajar(this.ordenOriginal).map((p) => ({ ...p, opciones: barajar(p.opciones) }))
      : this.ordenOriginal;
    this.realizacion.set({ ...realizacion, preguntas });
    this.actual.set(0);
  }

  /** Quita las respuestas marcadas de una sola pregunta; queda en blanco y las demás no cambian. */
  protected limpiarRespuesta(p: PreguntaRealizacion): void {
    this.form.get(this.clave(p.id))?.reset();
  }

  /** Ids de las respuestas marcadas en una pregunta (vacío = en blanco). */
  private seleccionadas(p: PreguntaRealizacion): number[] {
    const control = this.form.get(this.clave(p.id));
    if (!control) {
      return [];
    }
    if (p.multiple) {
      const marcadas = control.getRawValue() as Record<string, boolean>;
      return p.opciones.filter((r) => marcadas[this.clavePregunta(r.id)]).map((r) => r.id);
    }
    const elegida = control.getRawValue() as number | null;
    return elegida === null ? [] : [elegida];
  }
}