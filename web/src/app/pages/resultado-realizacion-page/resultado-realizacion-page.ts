import { DecimalPipe } from '@angular/common';
import { Component, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ResultadoRealizacion } from '../../shared/models/realizacion.model';

/**
 * TODO (T-27): pantalla provisional para cerrar el flujo de T-26. T-27 la sustituye por el detalle
 * (aciertos, respuestas elegidas y correctas) y el historial. Por ahora solo resume la nota
 * recibida en el estado del router.
 */
@Component({
  imports: [RouterLink, DecimalPipe],
  selector: 'app-resultado-realizacion-page',
  template: `
    <main class="aula-pagina">
      <div class="container py-4">
        <header class="aula-cabecera mb-4">
          <div>
            <p class="aula-migas">Resultado</p>
            <h1>Test entregado</h1>
          </div>
        </header>
        @if (aviso(); as mensaje) {
          <div class="alert alert-info" role="status">{{ mensaje }}</div>
        }
        @if (resultado(); as r) {
          <div class="aula-superficie p-4 mb-3">
            <p class="h2 mb-1">
              {{ r.puntuacionObtenida | number: '1.0-2' }} / {{ r.puntuacionMaxima | number: '1.0-2' }}
            </p>
            <p class="mb-0">{{ porcentaje() | number: '1.0-0' }} % de la puntuación total</p>
          </div>
        } @else {
          <p>El detalle del resultado estará disponible próximamente.</p>
        }
        <a class="btn btn-aula" routerLink="/catalogo">Volver al catálogo</a>
      </div>
    </main>
  `,
})
export class ResultadoRealizacionPage {
  protected readonly aviso = computed(
    () => (history.state as { aviso?: string } | null)?.aviso ?? null,
  );
  protected readonly resultado = computed(
    () => (history.state as { resultado?: ResultadoRealizacion } | null)?.resultado ?? null,
  );
  protected readonly porcentaje = computed(() => {
    const r = this.resultado();
    return r && r.puntuacionMaxima > 0 ? (r.puntuacionObtenida / r.puntuacionMaxima) * 100 : 0;
  });
}
