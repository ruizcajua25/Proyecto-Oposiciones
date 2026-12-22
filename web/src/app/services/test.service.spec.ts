import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { TestService } from './test.service';

describe('TestService', () => {
  let service: TestService;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/tests`;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(TestService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('envía solo los filtros informados', () => {
    service.listar({ nombre: '  derecho ', etiquetaId: 3, activo: null, page: 2, size: 10 }).subscribe();
    const req = http.expectOne((r) => r.url === url);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('nombre')).toBe('derecho');
    expect(req.request.params.get('etiquetaId')).toBe('3');
    expect(req.request.params.get('page')).toBe('2');
    expect(req.request.params.get('size')).toBe('10');
    expect(req.request.params.has('activo')).toBe(false);
    req.flush({ content: [], page: { size: 10, number: 2, totalElements: 0, totalPages: 0 } });
  });

  it('omite nombre vacío y envía activo=false cuando se pide', () => {
    service.listar({ nombre: '   ', activo: false, page: 0, size: 10 }).subscribe();
    const req = http.expectOne((r) => r.url === url);
    expect(req.request.params.has('nombre')).toBe(false);
    expect(req.request.params.get('activo')).toBe('false');
    req.flush({ content: [], page: { size: 10, number: 0, totalElements: 0, totalPages: 0 } });
  });

  it('pide el recuento por estado', () => {
    service.estado().subscribe();
    http.expectOne({ method: 'GET', url: `${url}/estado` }).flush({ total: 0, publicados: 0, borradores: 0 });
  });

  it('obtiene, crea, actualiza y elimina contra la URL de environment', () => {
    service.obtener(1).subscribe();
    http.expectOne({ method: 'GET', url: `${url}/1` }).flush({});

    const cuerpo = { nombre: 'Test', descripcion: null, etiquetaIds: [1], activo: false };
    service.crear(cuerpo).subscribe();
    const post = http.expectOne({ method: 'POST', url });
    expect(post.request.body).toEqual(cuerpo);
    post.flush({});

    service.actualizar(1, cuerpo).subscribe();
    http.expectOne({ method: 'PUT', url: `${url}/1` }).flush({});

    service.eliminar(1).subscribe();
    http.expectOne({ method: 'DELETE', url: `${url}/1` }).flush(null);
  });
});
