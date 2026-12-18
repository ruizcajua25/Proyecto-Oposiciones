import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { Estadisticas } from '../../shared/models/estadisticas.model';
import { EstadisticasPage } from './estadisticas-page';

const URL = `${environment.apiUrl}/estadisticas`;

const SIN_REALIZACIONES: Estadisticas = {
  resumen: {
    intentosCompletados: 0,
    preguntasTotales: 0,
    aciertos: 0,
    incorrectas: 0,
    sinResponder: 0,
    porcentajeAciertos: null,
  },
  ultimoIntento: null,
  evolucion: [],
  porEtiqueta: [],
  porTest: [],
};

describe('EstadisticasPage', () => {
  function crear() {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(EstadisticasPage);
    fixture.detectChanges();
    return { fixture, http, el: fixture.nativeElement as HTMLElement };
  }

  it('sin realizaciones muestra el estado vacío con enlace al catálogo y ningún gráfico', () => {
    const { fixture, http, el } = crear();
    http.expectOne({ method: 'GET', url: URL }).flush(SIN_REALIZACIONES);
    fixture.detectChanges();

    expect(el.textContent).toContain('Aún no tienes estadísticas');
    expect(el.querySelector('canvas')).toBeNull();
    expect(el.querySelector('a[href="/tests"]')).not.toBeNull();
    http.verify();
  });

  it('muestra el error y permite reintentar', () => {
    const { fixture, http, el } = crear();
    http.expectOne(URL).flush(null, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    expect(el.querySelector('[role="alert"]')).not.toBeNull();
    el.querySelector<HTMLButtonElement>('[role="alert"] button')?.click();
    http.expectOne(URL); // nueva petición
    http.verify();
  });
});
