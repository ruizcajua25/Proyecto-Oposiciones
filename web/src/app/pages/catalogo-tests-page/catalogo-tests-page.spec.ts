import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { CatalogoTestsPage } from './catalogo-tests-page';

describe('CatalogoTestsPage', () => {
  function montar() {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(CatalogoTestsPage);
    fixture.detectChanges();
    http
      .expectOne((r) => r.url === `${environment.apiUrl}/tests`)
      .flush({
        content: [
          {
            id: 7,
            nombre: 'Test 7',
            descripcion: '',
            activo: true,
            etiquetas: [],
            fechaEdicion: '2026-12-21T10:00:00Z',
          },
        ],
        page: { size: 9, number: 0, totalElements: 1, totalPages: 1 },
      });
    http.match(() => true).forEach((r) => r.flush([]));
    fixture.detectChanges();

    const pulsar = (texto: string) => {
      const botones = Array.from(
        (fixture.nativeElement as HTMLElement).querySelectorAll<HTMLButtonElement>('li button'),
      );
      botones.find((b) => b.textContent?.includes(texto))!.click();
      fixture.detectChanges();
    };
    const modoEnviado = () =>
      http.expectOne(`${environment.apiUrl}/tests/7/realizaciones`).request.body;
    return { pulsar, modoEnviado };
  }

  it('inicia la realización en modo simulacro si se ha elegido', () => {
    const { pulsar, modoEnviado } = montar();
    pulsar('Simulacro');
    pulsar('Empezar');
    expect(modoEnviado()).toEqual({ modo: 'SIMULACRO' });
  });

  it('inicia en modo práctica por defecto', () => {
    const { pulsar, modoEnviado } = montar();
    pulsar('Empezar');
    expect(modoEnviado()).toEqual({ modo: 'PRACTICA' });
  });
});
