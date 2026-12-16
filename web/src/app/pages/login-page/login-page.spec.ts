import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { LoginPage } from './login-page';

describe('LoginPage', () => {
  beforeEach(() => localStorage.clear());

  function crear() {
    TestBed.configureTestingModule({
      imports: [LoginPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(LoginPage);
    fixture.detectChanges();
    return fixture;
  }

  function rellenar(el: HTMLElement, username: string, password: string) {
    for (const [id, v] of [['username', username], ['password', password]]) {
      const i = el.querySelector<HTMLInputElement>('#' + id)!;
      i.value = v;
      i.dispatchEvent(new Event('input'));
    }
  }

  it('no envía con el formulario vacío', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    fixture.detectChanges();
    http.expectNone(() => true);
    expect(fixture.nativeElement.querySelector('.invalid-feedback').textContent).toContain('Introduce');
  });

  it('inicia sesión, guarda token y rol y navega', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    rellenar(fixture.nativeElement, 'admin', 'Admin1234');
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    const req = http.expectOne((r) => r.url.endsWith('/auth/login'));
    expect(req.request.body).toEqual({ username: 'admin', password: 'Admin1234' });
    req.flush({
      token: 'abc',
      tipo: 'Bearer',
      expiraEn: new Date(Date.now() + 3600_000).toISOString(),
      usuario: { id: 1, username: 'admin', email: 'a@a.es', rol: 'ADMIN', fechaCreacion: '' },
    });
    const auth = TestBed.inject(AuthService);
    expect(auth.token()).toBe('abc');
    expect(auth.esAdmin()).toBe(true);
    expect(navigate).toHaveBeenCalledWith(['/tests']);
  });

  it('muestra error con credenciales inválidas', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    rellenar(fixture.nativeElement, 'admin', 'mala');
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    http.expectOne((r) => r.url.endsWith('/auth/login')).flush({}, { status: 401, statusText: 'Unauthorized' });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.alert-danger').textContent).toContain('incorrectos');
    expect(TestBed.inject(AuthService).autenticado()).toBe(false);
  });

  it('restaura la sesión guardada y la descarta si caducó', () => {
    const usuario = { id: 1, username: 'u', email: 'u@u.es', rol: 'USER', fechaCreacion: '' };
    localStorage.setItem(
      'oposiciones.sesion',
      JSON.stringify({ token: 't', expiraEn: new Date(Date.now() + 60_000).toISOString(), usuario }),
    );
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    expect(TestBed.inject(AuthService).rol()).toBe('USER');

    TestBed.resetTestingModule();
    localStorage.setItem(
      'oposiciones.sesion',
      JSON.stringify({ token: 't', expiraEn: new Date(Date.now() - 1000).toISOString(), usuario }),
    );
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    expect(TestBed.inject(AuthService).autenticado()).toBe(false);
    expect(localStorage.getItem('oposiciones.sesion')).toBeNull();
  });
});
