import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { RealizarTestPage } from './realizar-test-page';

const URL = `${environment.apiUrl}/realizaciones/7/en-curso`;

const REALIZACION = {
  id: 7,
  testId: 1,
  testNombre: 'Test de prueba',
  testDescripcion: null,
  estado: 'EN_CURSO',
  fechaInicio: '2026-12-21T10:00:00',
  puntuacionMaxima: 2,
  preguntas: [
    {
      id: 1,
      enunciado: 'Pregunta de una respuesta',
      orden: 1,
      puntuacion: 1,
      multiple: false,
      opciones: [
        { id: 11, texto: 'Uno', orden: 1 },
        { id: 12, texto: 'Dos', orden: 2 },
      ],
    },
    {
      id: 2,
      enunciado: 'Pregunta de varias respuestas',
      orden: 2,
      puntuacion: 1,
      multiple: true,
      opciones: [
        { id: 21, texto: 'Tres', orden: 1 },
        { id: 22, texto: 'Cuatro', orden: 2 },
      ],
    },
  ],
};

describe('RealizarTestPage: limpiar respuesta', () => {
  function crear() {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(RealizarTestPage);
    fixture.componentRef.setInput('id', '7');
    fixture.detectChanges();
    http.expectOne(URL).flush(REALIZACION);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const entradas = () => Array.from(el.querySelectorAll<HTMLInputElement>('fieldset input'));
    const limpiar = () =>
      Array.from(el.querySelectorAll<HTMLButtonElement>('button')).find((b) =>
        b.textContent?.includes('Limpiar respuesta'),
      )!;
    const siguiente = () =>
      Array.from(el.querySelectorAll<HTMLButtonElement>('button')).find((b) =>
        b.textContent?.includes('Siguiente'),
      )!;
    const marcar = (indice: number) => {
      entradas()[indice].click();
      fixture.detectChanges();
    };
    return { fixture, http, el, entradas, limpiar, siguiente, marcar };
  }

  it('el botón está desactivado hasta que se marca una respuesta', () => {
    const { limpiar, marcar, fixture } = crear();
    expect(limpiar().disabled).toBe(true);

    marcar(0);
    expect(limpiar().disabled).toBe(false);
    fixture.detectChanges();
  });

  it('en una pregunta de una respuesta la deja en blanco', () => {
    const { el, entradas, limpiar, marcar, fixture } = crear();
    marcar(1);
    expect(el.textContent).toContain('1 de 2 respondidas');

    limpiar().click();
    fixture.detectChanges();

    expect(entradas().every((e) => !e.checked)).toBe(true);
    expect(el.textContent).toContain('0 de 2 respondidas');
    expect(limpiar().disabled).toBe(true);
  });

  it('en una pregunta de varias respuestas quita todas las marcadas', () => {
    const { el, entradas, limpiar, marcar, siguiente, fixture } = crear();
    siguiente().click();
    fixture.detectChanges();
    marcar(0);
    marcar(1);
    expect(entradas().every((e) => e.checked)).toBe(true);

    limpiar().click();
    fixture.detectChanges();

    expect(entradas().every((e) => !e.checked)).toBe(true);
    expect(el.textContent).toContain('0 de 2 respondidas');
  });

  it('solo limpia la pregunta actual y conserva las demás', () => {
    const { el, limpiar, marcar, siguiente, fixture } = crear();
    marcar(0);
    siguiente().click();
    fixture.detectChanges();
    marcar(0);
    expect(el.textContent).toContain('2 de 2 respondidas');

    limpiar().click();
    fixture.detectChanges();

    expect(el.textContent).toContain('1 de 2 respondidas');
  });
});
