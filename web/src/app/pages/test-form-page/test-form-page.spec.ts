import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { AuthService, Rol } from '../../core/services/auth.service';
import { TestFormPage } from './test-form-page';

const URL = `${environment.apiUrl}/tests`;
const ETIQUETAS = [
  { id: 1, nombre: 'fácil' },
  { id: 2, nombre: 'difícil' },
];

describe('TestFormPage', () => {
  let fixture: ComponentFixture<TestFormPage>;
  let http: HttpTestingController;

  function crear(rol: Rol | null, id?: string): HTMLElement {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    TestBed.inject(AuthService).rol.set(rol);
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TestFormPage);
    if (id !== undefined) {
      fixture.componentRef.setInput('id', id);
    }
    fixture.detectChanges();
    if (rol === 'ADMIN') {
      http.expectOne({ method: 'GET', url: `${environment.apiUrl}/etiquetas` }).flush(ETIQUETAS);
    }
    return fixture.nativeElement as HTMLElement;
  }

  const enviar = (el: HTMLElement) =>
    (el.querySelector('button[type=submit]') as HTMLButtonElement).click();

  afterEach(() => http.verify());

  it('un USER no ve el formulario', () => {
    const el = crear('USER');
    fixture.detectChanges();
    expect(el.textContent).toContain('Solo los administradores');
    expect(el.querySelector('form')).toBeNull();
  });

  it('no envía nada si el nombre es inválido', () => {
    const el = crear('ADMIN');
    fixture.detectChanges();
    enviar(el);
    fixture.detectChanges();
    expect(el.textContent).toContain('El título es obligatorio.');
  });

  it('crea el test con las etiquetas marcadas y vuelve al listado', () => {
    const el = crear('ADMIN');
    fixture.detectChanges();
    const navegar = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    fixture.componentInstance['form'].patchValue({ nombre: '  Test nuevo  ', descripcion: '  ' });
    (el.querySelector('#test-etiqueta-2') as HTMLInputElement).click();
    enviar(el);

    const req = http.expectOne({ method: 'POST', url: URL });
    expect(req.request.body).toEqual({
      nombre: 'Test nuevo',
      descripcion: null,
      etiquetaIds: [2],
      activo: false,
    });
    req.flush({});
    expect(navegar).toHaveBeenCalledWith(['/tests']);
  });

  it('en edición carga el test y lo actualiza con PUT', () => {
    const el = crear('ADMIN', '7');
    http.expectOne({ method: 'GET', url: `${URL}/7` }).flush({
      id: 7,
      nombre: 'Original',
      descripcion: 'Desc',
      activo: true,
      etiquetas: [ETIQUETAS[0]],
    });
    fixture.detectChanges();
    expect((el.querySelector('#test-nombre') as HTMLInputElement).value).toBe('Original');
    expect((el.querySelector('#test-etiqueta-1') as HTMLInputElement).checked).toBe(true);
    expect((el.querySelector('#test-estado') as HTMLSelectElement).value).toBe('publicado');

    vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    enviar(el);
    const req = http.expectOne({ method: 'PUT', url: `${URL}/7` });
    expect(req.request.body).toEqual({
      nombre: 'Original',
      descripcion: 'Desc',
      etiquetaIds: [1],
      activo: true,
    });
    req.flush({});
  });

  it('un test nuevo empieza como borrador y se puede publicar al crearlo', () => {
    const el = crear('ADMIN');
    fixture.detectChanges();
    expect((el.querySelector('#test-estado') as HTMLSelectElement).value).toBe('borrador');

    vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture.componentInstance['form'].patchValue({ nombre: 'Test publicado', estado: 'publicado' });
    enviar(el);
    const req = http.expectOne({ method: 'POST', url: URL });
    expect(req.request.body.activo).toBe(true);
    req.flush({});
  });

  it('pinta en el campo el error de validación del servidor (invalid-params)', () => {
    const el = crear('ADMIN');
    fixture.detectChanges();
    fixture.componentInstance['form'].patchValue({ nombre: 'Test válido' });
    enviar(el);
    http.expectOne({ method: 'POST', url: URL }).flush(
      { status: 400, 'invalid-params': [{ campo: 'nombre', mensaje: 'nombre no permitido' }] },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();
    expect(el.querySelector('#test-nombre-error')?.textContent).toContain('nombre no permitido');
  });

  it('muestra un error general si el servidor falla', () => {
    const el = crear('ADMIN');
    fixture.detectChanges();
    fixture.componentInstance['form'].patchValue({ nombre: 'Test válido' });
    enviar(el);
    http
      .expectOne({ method: 'POST', url: URL })
      .flush(null, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();
    expect(el.querySelector('.alert-danger')?.textContent).toContain('Error del servidor');
  });
});
