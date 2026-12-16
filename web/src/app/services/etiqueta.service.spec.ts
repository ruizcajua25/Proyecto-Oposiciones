import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { EtiquetaService } from './etiqueta.service';

describe('EtiquetaService', () => {
  let service: EtiquetaService;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/etiquetas`;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(EtiquetaService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lista, crea, actualiza y elimina contra la URL de environment', () => {
    service.listar().subscribe();
    http.expectOne({ method: 'GET', url }).flush([]);

    service.crear({ nombre: 'fácil' }).subscribe();
    const post = http.expectOne({ method: 'POST', url });
    expect(post.request.body).toEqual({ nombre: 'fácil' });
    post.flush({ id: 1, nombre: 'fácil' });

    service.actualizar(1, { nombre: 'medio' }).subscribe();
    http.expectOne({ method: 'PUT', url: `${url}/1` }).flush({ id: 1, nombre: 'medio' });

    service.eliminar(1).subscribe();
    http.expectOne({ method: 'DELETE', url: `${url}/1` }).flush(null, { status: 204, statusText: 'No Content' });
  });
});
