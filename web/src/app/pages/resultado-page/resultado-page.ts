import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RealizacionService } from '../../services/realizacion.service';
import { ResultadoRealizacion } from '../../shared/models/realizacion.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

/** Detalle de una realización finalizada: puntuación total y, por pregunta, elegidas y correctas. */
@Component({
  imports: [RouterLink, DatePipe, DecimalPipe],
  selector: 'app-resultado-page',
  templateUrl: './resultado-page.html',
})
export class ResultadoPage implements OnInit {
  private readonly servicio = inject(RealizacionService);

  /** Parámetro de ruta `:id` (withComponentInputBinding). */
  readonly id = input.required({ transform: numberAttribute });

  protected readonly resultado = signal<ResultadoRealizacion | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly tieneFallos = computed(
    () => this.resultado()?.preguntas.some((p) => !p.correcta) ?? false,
  );

  ngOnInit(): void {
    this.cargar();
  }

  protected formatearTiempo(segundos: number | null): string {
    if (segundos == null) return '—';
    const min = Math.floor(segundos / 60);
    const seg = segundos % 60;
    return min > 0 ? `${min}m ${seg}s` : `${seg}s`;
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.servicio.detalle(this.id()).subscribe({
      next: (r) => {
        this.resultado.set(r);
        this.cargando.set(false);
      },
      error: (e: unknown) => {
        this.error.set(mensajeErrorHttp(e));
        this.cargando.set(false);
      },
    });
  }
}