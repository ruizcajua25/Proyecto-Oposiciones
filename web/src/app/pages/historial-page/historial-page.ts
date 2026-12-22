import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RealizacionService } from '../../services/realizacion.service';
import { RealizacionResumen } from '../../shared/models/realizacion.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

const TAMANO_PAGINA = 10;

/** Historial paginado de realizaciones del usuario, con enlace al detalle de las finalizadas. */
@Component({
  imports: [RouterLink, DatePipe, DecimalPipe],
  selector: 'app-historial-page',
  templateUrl: './historial-page.html',
})
export class HistorialPage implements OnInit {
  private readonly servicio = inject(RealizacionService);

  protected readonly realizaciones = signal<RealizacionResumen[]>([]);
  protected readonly pagina = signal(0);
  protected readonly totalPaginas = signal(0);
  protected readonly totalElementos = signal(0);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly vacio = computed(
    () => !this.cargando() && !this.error() && this.realizaciones().length === 0,
  );
  protected readonly hayAnterior = computed(() => this.pagina() > 0);
  protected readonly haySiguiente = computed(() => this.pagina() + 1 < this.totalPaginas());

  ngOnInit(): void {
    this.cargar(0);
  }

  protected formatearTiempo(segundos: number | null): string {
    if (segundos == null) return '—';
    const min = Math.floor(segundos / 60);
    const seg = segundos % 60;
    return min > 0 ? `${min}m ${seg}s` : `${seg}s`;
  }

  protected cargar(pagina = this.pagina()): void {
    this.cargando.set(true);
    this.error.set(null);
    this.servicio.historial(pagina, TAMANO_PAGINA).subscribe({
      next: (respuesta) => {
        this.realizaciones.set(respuesta.content);
        this.pagina.set(respuesta.page.number);
        this.totalPaginas.set(respuesta.page.totalPages);
        this.totalElementos.set(respuesta.page.totalElements);
        this.cargando.set(false);
      },
      error: (e: unknown) => {
        this.error.set(mensajeErrorHttp(e));
        this.cargando.set(false);
      },
    });
  }
}