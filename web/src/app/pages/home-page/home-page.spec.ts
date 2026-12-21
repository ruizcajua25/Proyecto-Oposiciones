import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { HomePage } from './home-page';

describe('HomePage', () => {
  it('el contador muestra el total de tests y no solo los de la vista previa', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(HomePage);
    fixture.detectChanges();

    const test = (id: number) => ({
      id,
      nombre: `Test ${id}`,
      descripcion: '',
      activo: true,
      etiquetas: [],
      fechaEdicion: '2026-12-21T10:00:00Z',
    });
    http
      .expectOne((r) => r.url === `${environment.apiUrl}/tests`)
      .flush({
        content: [test(1), test(2), test(3)],
        page: { size: 6, number: 0, totalElements: 25, totalPages: 5 },
      });
    http.match(() => true).forEach((r) => r.flush({ content: [], page: { totalElements: 0 } }));
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('25 tests disponibles');
  });
});
