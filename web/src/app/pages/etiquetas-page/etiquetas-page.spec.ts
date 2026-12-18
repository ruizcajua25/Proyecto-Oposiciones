import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { AuthService, Rol } from '../../core/services/auth.service';
import { EtiquetasPage } from './etiquetas-page';

const URL = `${environment.apiUrl}/etiquetas`;
const LISTA = [
  { id: 1, nombre: 'fácil' },
  { id: 2, nombre: 'medio' },
];

describe('EtiquetasPage', () => {
  let fixture: ComponentFixture<EtiquetasPage>;
  let http: HttpTestingController;

  function crear(rol: Rol | null): HTMLElement {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])] });
    TestBed.inject(AuthService).rol.set(rol);
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(EtiquetasPage);
    fixture.detectChanges();
    http.expectOne({ method: 'GET', url: URL }).flush(LISTA);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  const botones = (el: HTMLElement) =>
    Array.from(el.querySelectorAll('button')).map((b) => b.textContent?.trim());

  afterEach(() => http.verify());

  it('USER ve el listado en solo lectura', () => {
    const el = crear('USER');
    expect(el.querySelectorAll('li').length).toBe(2);
    expect(botones(el)).toEqual([]);
  });

  it('ADMIN ve los controles de creación, edición y borrado', () => {
    const el = crear('ADMIN');
    expect(botones(el)).toContain('+ Nueva etiqueta');
    expect(botones(el).filter((t) => t === 'Editar').length).toBe(2);
    expect(botones(el).filter((t) => t === 'Eliminar').length).toBe(2);
  });

  it('muestra el mensaje del servidor en el campo cuando el nombre está duplicado (409)', () => {
    const el = crear('ADMIN');
    (Array.from(el.querySelectorAll('button')).find((b) => b.textContent?.trim() === '+ Nueva etiqueta') as HTMLButtonElement).click();
    fixture.detectChanges();

    const input = el.querySelector('#nombre-etiqueta') as HTMLInputElement;
    input.value = '  FÁCIL ';
    input.dispatchEvent(new Event('input'));
    (el.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));

    const req = http.expectOne({ method: 'POST', url: URL });
    expect(req.request.body).toEqual({ nombre: 'FÁCIL' });
    req.flush(
      { status: 409, detail: "Ya existe una etiqueta con el nombre 'FÁCIL'" },
      { status: 409, statusText: 'Conflict' },
    );
    fixture.detectChanges();

    expect(el.querySelector('.invalid-feedback')?.textContent).toContain('Ya existe una etiqueta');
  });

  it('no envía el formulario si el nombre no es válido', () => {
    const el = crear('ADMIN');
    (Array.from(el.querySelectorAll('button')).find((b) => b.textContent?.trim() === '+ Nueva etiqueta') as HTMLButtonElement).click();
    fixture.detectChanges();

    const input = el.querySelector('#nombre-etiqueta') as HTMLInputElement;
    input.value = ' a ';
    input.dispatchEvent(new Event('input'));
    (el.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
    fixture.detectChanges();

    http.expectNone({ method: 'POST', url: URL });
    expect(el.querySelector('.invalid-feedback')?.textContent).toContain('al menos 2');
  });

  it('pide confirmación antes de borrar y refresca la lista', () => {
    const el = crear('ADMIN');
    (el.querySelector('[aria-label="Eliminar fácil"]') as HTMLButtonElement).click();
    fixture.detectChanges();
    http.expectNone({ method: 'DELETE', url: `${URL}/1` });
    expect(el.textContent).toContain('¿Eliminar «fácil»?');

    (Array.from(el.querySelectorAll('button')).find((b) => b.textContent?.trim() === 'Confirmar') as HTMLButtonElement).click();
    http.expectOne({ method: 'DELETE', url: `${URL}/1` }).flush(null, { status: 204, statusText: 'No Content' });
    http.expectOne({ method: 'GET', url: URL }).flush([LISTA[1]]);
    fixture.detectChanges();

    expect(el.querySelectorAll('li').length).toBe(1);
    expect(el.querySelector('[role="status"]')?.textContent).toContain('eliminada');
  });

  it('muestra error y permite reintentar si falla la carga', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(EtiquetasPage);
    fixture.detectChanges();
    http.expectOne({ method: 'GET', url: URL }).flush(null, { status: 0, statusText: 'Unknown' });
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No se pudo conectar');
  });
});
