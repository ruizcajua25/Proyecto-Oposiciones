import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { NgbConfig } from '@ng-bootstrap/ng-bootstrap';
import { environment } from '../../../environments/environment';
import { AuthService, Rol } from '../../core/services/auth.service';
import { TestsPage } from './tests-page';

const URL = `${environment.apiUrl}/tests`;
const URL_ETIQUETAS = `${environment.apiUrl}/etiquetas`;

function pagina(numero: number, totalPaginas: number, nombres: string[]) {
  return {
    content: nombres.map((nombre, i) => ({
      id: numero * 100 + i + 1,
      nombre,
      descripcion: null,
      activo: i !== 1, // el segundo es un borrador
      etiquetas: [{ id: 1, nombre: 'fácil' }],
      fechaEdicion: '2026-06-12T10:00:00Z',
    })),
    page: { size: 10, number: numero, totalElements: totalPaginas * 10, totalPages: totalPaginas },
  };
}

describe('TestsPage', () => {
  let fixture: ComponentFixture<TestsPage>;
  let http: HttpTestingController;

  function crear(rol: Rol | null): HTMLElement {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    TestBed.inject(NgbConfig).animation = false; // el modal se cierra al instante
    TestBed.inject(AuthService).rol.set(rol);
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TestsPage);
    fixture.detectChanges();
    http.expectOne({ method: 'GET', url: URL_ETIQUETAS }).flush([{ id: 1, nombre: 'fácil' }]);
    if (rol === 'ADMIN') {
      http
        .expectOne({ method: 'GET', url: `${URL}/estado` })
        .flush({ total: 5, publicados: 3, borradores: 2 });
    }
    http
      .expectOne((r) => r.url === URL && r.params.get('page') === '0')
      .flush(pagina(0, 2, ['Derecho', 'Informática']));
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  const textos = (el: ParentNode, selector: string) =>
    Array.from(el.querySelectorAll(selector)).map((n) => n.textContent?.trim());

  const boton = (el: ParentNode, texto: string) =>
    Array.from(el.querySelectorAll('button')).find(
      (b) => b.textContent?.trim() === texto,
    ) as HTMLButtonElement;

  afterEach(() => {
    http.verify();
    document.querySelectorAll('ngb-modal-window, ngb-modal-backdrop').forEach((n) => n.remove());
  });

  it('USER ve la tabla sin controles de gestión, sin estado y sin resumen', () => {
    const el = crear('USER');
    expect(el.querySelectorAll('tbody tr').length).toBe(2);
    expect(textos(el, 'a, button')).not.toContain('+ Crear test');
    expect(textos(el, 'a, button')).not.toContain('Editar');
    expect(textos(el, 'th')).not.toContain('Estado');
    expect(el.querySelector('#filtro-estado')).toBeNull();
    expect(el.textContent).not.toContain('publicados');
  });

  it('USER tiene «Empezar →» en cada fila y ADMIN no', () => {
    expect(textos(crear('USER'), 'tbody button')).toEqual(['Empezar →', 'Empezar →']);
  });

  it('«Empezar →» inicia la realización y abre la pantalla de respuestas', () => {
    const el = crear('USER');
    const navegar = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    (el.querySelector('tbody button') as HTMLButtonElement).click();
    const realizacion = { id: 42, testId: 1, preguntas: [] };
    http.expectOne({ method: 'POST', url: `${URL}/1/realizaciones` }).flush(realizacion);
    expect(navegar).toHaveBeenCalledWith(['/realizaciones', 42], { state: { realizacion: expect.anything() } });
  });

  it('si el test no se puede iniciar (409) muestra el error y no navega', () => {
    const el = crear('USER');
    const navegar = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    (el.querySelector('tbody button') as HTMLButtonElement).click();
    http
      .expectOne({ method: 'POST', url: `${URL}/1/realizaciones` })
      .flush({ detail: 'El test 1 no tiene preguntas' }, { status: 409, statusText: 'Conflict' });
    fixture.detectChanges();
    expect(navegar).not.toHaveBeenCalled();
    expect(el.querySelector('[role="alert"]')).not.toBeNull();
  });

  it('ADMIN ve crear, etiquetas, editar, estado y el resumen del recuento', () => {
    const el = crear('ADMIN');
    expect(textos(el, 'a')).toContain('+ Crear test');
    expect(textos(el, 'a')).toContain('Etiquetas');
    expect(textos(el, 'a').filter((t) => t === 'Editar').length).toBe(2);
    expect(textos(el, '.aula-estado')).toEqual(['Publicado', 'Borrador']);
    expect(el.textContent).toContain('5 tests · 3 publicados · 2 borradores');
    expect(el.querySelector('#filtro-estado')).not.toBeNull();
  });

  it('solo se puede eliminar un test publicado', () => {
    const el = crear('ADMIN');
    expect(textos(el, 'button').filter((t) => t === 'Eliminar').length).toBe(1);
  });

  it('buscar aplica los filtros y vuelve a la primera página', () => {
    const el = crear('ADMIN');
    fixture.componentInstance['filtros'].patchValue({ nombre: 'der', etiquetaId: 1, estado: 'inactivos' });
    boton(el, 'Buscar').click();
    const req = http.expectOne((r) => r.url === URL);
    expect(req.request.params.get('nombre')).toBe('der');
    expect(req.request.params.get('etiquetaId')).toBe('1');
    expect(req.request.params.get('activo')).toBe('false');
    expect(req.request.params.get('page')).toBe('0');
    req.flush(pagina(0, 1, []));
    fixture.detectChanges();
    expect(el.textContent).toContain('No hay tests que coincidan');
  });

  it('el USER nunca envía el filtro de estado', () => {
    const el = crear('USER');
    boton(el, 'Buscar').click();
    const req = http.expectOne((r) => r.url === URL);
    expect(req.request.params.has('activo')).toBe(false);
    req.flush(pagina(0, 1, ['Derecho']));
  });

  it('muestra el rango y la paginación y pide la página siguiente', () => {
    const el = crear('USER');
    expect(el.textContent).toContain('Mostrando 1–2 de 20 tests');
    expect(el.textContent).toContain('1 / 2');
    expect(boton(el, '← Anterior').disabled).toBe(true);

    boton(el, 'Siguiente →').click();
    const req = http.expectOne((r) => r.url === URL);
    expect(req.request.params.get('page')).toBe('1');
    req.flush(pagina(1, 2, ['Otro']));
    fixture.detectChanges();
    expect(el.textContent).toContain('2 / 2');
    expect(el.textContent).toContain('Mostrando 11–11 de 20 tests');
    expect(textos(el, '.aula-num')).toEqual(['11']);
  });

  it('eliminar pide confirmación en un modal y recarga listado y resumen', async () => {
    const el = crear('ADMIN');
    boton(el, 'Eliminar').click();
    fixture.detectChanges();

    const modal = document.querySelector('ngb-modal-window') as HTMLElement;
    expect(modal.textContent).toContain('¿Eliminar este test?');
    expect(modal.textContent).toContain('Derecho');
    expect(http.match(() => true).length).toBe(0); // todavía no se ha borrado nada

    boton(modal, 'Eliminar test').click();
    await fixture.whenStable(); // el resultado del modal es una promesa
    http.expectOne({ method: 'DELETE', url: `${URL}/1` }).flush(null);
    http.expectOne({ method: 'GET', url: `${URL}/estado` }).flush({ total: 5, publicados: 2, borradores: 3 });
    http.expectOne((r) => r.url === URL).flush(pagina(0, 1, ['Informática']));
    fixture.detectChanges();
    expect(el.textContent).toContain('Test «Derecho» eliminado');
    expect(el.textContent).toContain('2 publicados · 3 borradores');
  });

  it('cancelar el modal no borra nada', async () => {
    const el = crear('ADMIN');
    boton(el, 'Eliminar').click();
    fixture.detectChanges();
    const modal = document.querySelector('ngb-modal-window') as HTMLElement;
    boton(modal, 'Cancelar').click();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(document.querySelector('ngb-modal-window')).toBeNull();
    expect(el.querySelectorAll('tbody tr').length).toBe(2);
  });
});
