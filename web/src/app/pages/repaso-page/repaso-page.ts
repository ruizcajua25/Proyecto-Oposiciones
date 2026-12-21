import { Component, computed, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RealizacionService } from '../../services/realizacion.service';
import { PreguntaRepaso, ResultadoRepaso } from '../../shared/models/realizacion.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

/** Repaso aislado: las respuestas se corrigen en el servidor sin persistir otra realización. */
@Component({
  selector: 'app-repaso-page',
  imports: [RouterLink],
  templateUrl: './repaso-page.html',
  styleUrl: './repaso-page.css',
})
export class RepasoPage implements OnInit {
  // [T-64] INICIO CAMBIO
  /** Sin id (ruta /repaso) es el repaso global de falladas y en blanco (T-64). */
  readonly id = input(undefined, {
    transform: (v: unknown) => (v === undefined ? undefined : numberAttribute(v)),
  });
  private readonly servicio = inject(RealizacionService);

  protected readonly repaso = signal<{ testNombre?: string; preguntas: PreguntaRepaso[] } | null>(null);
  // [T-64] FIN CAMBIO
  protected readonly respuestas = signal<Record<number, number[]>>({});
  protected readonly resultado = signal<ResultadoRepaso | null>(null);
  protected readonly cargando = signal(true);
  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly total = computed(() => this.repaso()?.preguntas.length ?? 0);

  ngOnInit(): void {
    this.servicio.obtenerRepaso(this.id()).subscribe({
      next: (r) => {
        this.repaso.set(r);
        this.cargando.set(false);
        // [T-64] INICIO CAMBIO
        if (!r.preguntas.length && this.id() !== undefined) this.error.set('Esta realización no tiene preguntas falladas que repasar.');
        // [T-64] FIN CAMBIO
      },
      error: (e: unknown) => { this.error.set(mensajeErrorHttp(e)); this.cargando.set(false); },
    });
  }

  protected seleccionada(preguntaId: number, respuestaId: number): boolean {
    return (this.respuestas()[preguntaId] ?? []).includes(respuestaId);
  }

  protected alternar(p: PreguntaRepaso, respuestaId: number): void {
    if (this.resultado()) return;
    this.respuestas.update((actual) => {
      const elegidas = actual[p.id] ?? [];
      const nuevas = p.multiple
        ? (elegidas.includes(respuestaId) ? elegidas.filter((id) => id !== respuestaId) : [...elegidas, respuestaId])
        : [respuestaId];
      return { ...actual, [p.id]: nuevas };
    });
  }

  protected corregir(): void {
    const repaso = this.repaso();
    if (!repaso || this.enviando() || this.resultado()) return;
    this.enviando.set(true);
    this.error.set(null);
    this.servicio.corregirRepaso(this.id(), {
      respuestas: repaso.preguntas.map((p) => ({
        preguntaId: p.id,
        respuestaIds: this.respuestas()[p.id] ?? [],
      })),
    }).subscribe({
      next: (r) => { this.resultado.set(r); this.enviando.set(false); },
      error: (e: unknown) => { this.error.set(mensajeErrorHttp(e)); this.enviando.set(false); },
    });
  }
}
