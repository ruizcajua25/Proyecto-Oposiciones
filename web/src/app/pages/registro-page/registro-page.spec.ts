import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RegistroPage } from './registro-page';

describe('RegistroPage', () => {
  function crear() {
    TestBed.configureTestingModule({
      imports: [RegistroPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(RegistroPage);
    fixture.detectChanges();
    return fixture;
  }

  function rellenar(el: HTMLElement, username: string, email: string, password: string) {
    const set = (id: string, v: string) => {
      const i = el.querySelector<HTMLInputElement>('#' + id)!;
      i.value = v;
      i.dispatchEvent(new Event('input'));
    };
    set('username', username);
    set('email', email);
    set('password', password);
  }

  it('no envía si el formulario es inválido y muestra errores', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    fixture.detectChanges();
    http.expectNone(() => true);
    expect(fixture.nativeElement.querySelector('.invalid-feedback').textContent).toContain(
      'obligatorio',
    );
  });

  it('registra y redirige al login', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    rellenar(fixture.nativeElement, 'ana.perez', 'ana@example.com', 'Secreta123');
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    const req = http.expectOne((r) => r.url.endsWith('/auth/register'));
    expect(req.request.body).toEqual({
      username: 'ana.perez',
      email: 'ana@example.com',
      password: 'Secreta123',
    });
    req.flush({});
    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { registrado: true } });
  });

  it('muestra el detalle del 409 del servidor', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    rellenar(fixture.nativeElement, 'ana.perez', 'ana@example.com', 'Secreta123');
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    http
      .expectOne((r) => r.url.endsWith('/auth/register'))
      .flush({ detail: 'El email ya está en uso' }, { status: 409, statusText: 'Conflict' });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.alert-danger').textContent).toContain(
      'El email ya está en uso',
    );
  });
});
