import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { PaginaBanco } from '../shared/models/test-composicion.model';
import { TAMANO_PAGINA_BANCO, TestComposicionService } from './test-composicion.service';

describe('TestComposicionService', () => {
  let service: TestComposicionService;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/preguntas`;

  const pregunta = {
    id: 7,
    enunciado: '¿Pregunta nueva?',
    fechaCreacion: '2026-12-18T10:00:00Z',
    respuestas: [],
    numeroTests: 2,
    tests: [],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(TestComposicionService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('pide el banco a la API, con la búsqueda y la página, las más recientes primero', () => {
    let resultado: PaginaBanco | undefined;
    service.listarPreguntasDisponibles('  constitución ', 1).subscribe((r) => (resultado = r));

    const req = http.expectOne((r) => r.url === url);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('texto')).toBe('constitución');
    expect(req.request.params.get('page')).toBe('1');
    expect(req.request.params.get('size')).toBe(String(TAMANO_PAGINA_BANCO));
    expect(req.request.params.get('sort')).toBe('id,desc');
    req.flush({ content: [pregunta], last: false });

    expect(resultado).toEqual({
      preguntas: [{ id: 7, enunciado: '¿Pregunta nueva?', numeroTests: 2 }],
      hayMas: true,
    });
  });

  it('sin búsqueda no envía texto e indica cuándo no hay más páginas', () => {
    let resultado: PaginaBanco | undefined;
    service.listarPreguntasDisponibles('   ', 0).subscribe((r) => (resultado = r));

    const req = http.expectOne((r) => r.url === url);
    expect(req.request.params.has('texto')).toBe(false);
    req.flush({ content: [], last: true });

    expect(resultado?.hayMas).toBe(false);
  });
});
