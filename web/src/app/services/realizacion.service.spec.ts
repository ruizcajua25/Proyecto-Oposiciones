import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { RealizacionService } from './realizacion.service';

/**
 * T-51: antes, iniciar y finalizar se simulaban en el cliente (mock con id -1) y nunca llegaban a
 * la API, así que la realización no existía en BD y el historial no podía mostrarla. Estos tests
 * fijan que el flujo va siempre contra la API real.
 */
describe('RealizacionService (flujo contra la API)', () => {
  let service: RealizacionService;
  let http: HttpTestingController;
  const api = environment.apiUrl;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(RealizacionService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('iniciar crea la realización en la API', () => {
    service.iniciar(7).subscribe();
    http.expectOne({ method: 'POST', url: `${api}/tests/7/realizaciones` }).flush({});
  });

  it('finalizar envía las respuestas a la API, también con ids cualesquiera', () => {
    service.finalizar(-1, { respuestas: [] }).subscribe();
    http.expectOne({ method: 'PUT', url: `${api}/realizaciones/-1/finalizar` }).flush({});
  });

  it('el historial se pide a la API en cada llamada, sin cachear', () => {
    service.historial(0, 10).subscribe();
    service.historial(0, 10).subscribe();
    const peticiones = http.match((r) => r.method === 'GET' && r.url === `${api}/realizaciones`);
    expect(peticiones.length).toBe(2);
    peticiones.forEach((p) => p.flush({ content: [], page: { size: 10, number: 0, totalElements: 0, totalPages: 0 } }));
  });

  it('historial envía el filtro de estado solo cuando se pide (T-52)', () => {
    service.historial(0, 1, 'FINALIZADA').subscribe();
    const filtrada = http.expectOne((r) => r.url === `${api}/realizaciones`);
    expect(filtrada.request.params.get('estado')).toBe('FINALIZADA');
    filtrada.flush({ content: [], page: { size: 1, number: 0, totalElements: 0, totalPages: 0 } });

    service.historial(0, 1).subscribe();
    const sinFiltro = http.expectOne((r) => r.url === `${api}/realizaciones`);
    expect(sinFiltro.request.params.has('estado')).toBe(false);
    sinFiltro.flush({ content: [], page: { size: 1, number: 0, totalElements: 0, totalPages: 0 } });
  });
});
