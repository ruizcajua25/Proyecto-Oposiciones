import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { ResultadoPage } from './resultado-page';

const pregunta = (id: number, seleccionadas: number[], correcta: boolean) => ({
  preguntaId: id,
  enunciado: `Pregunta ${id}`,
  correcta,
  puntuacionObtenida: correcta ? 1 : 0,
  puntuacionMaxima: 1,
  respuestasSeleccionadas: seleccionadas,
  respuestasCorrectas: [1],
  opciones: [
    { id: 1, texto: 'A', seleccionada: seleccionadas.includes(1), correcta: true },
    { id: 2, texto: 'B', seleccionada: seleccionadas.includes(2), correcta: false },
  ],
});

describe('ResultadoPage', () => {
  it('distingue acierto, fallo y pregunta en blanco', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(ResultadoPage);
    fixture.componentRef.setInput('id', 5);
    fixture.detectChanges();
    http.expectOne(`${environment.apiUrl}/realizaciones/5`).flush({
      id: 5,
      testId: 1,
      estado: 'FINALIZADA',
      fechaInicio: '2026-12-21T10:00:00Z',
      fechaFin: '2026-12-21T10:05:00Z',
      puntuacionObtenida: 1,
      puntuacionMaxima: 3,
      preguntas: [pregunta(1, [1], true), pregunta(2, [2], false), pregunta(3, [], false)],
    });
    fixture.detectChanges();

    const textos = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('ol > li > div > span'),
    ).map((e) => e.textContent ?? '');
    expect(textos.length).toBe(3);
    expect(textos[0]).toContain('Acierto');
    expect(textos[1]).toContain('Fallo');
    expect(textos[2]).toContain('En blanco');
    http.verify();
  });
});
