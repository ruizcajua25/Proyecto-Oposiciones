import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../../environments/environment';
import { AuthService } from '../../services/auth.service';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let http: HttpClient;
  let ctrl: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'login', children: [] }]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    ctrl = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
    (auth as unknown as { _token: { set(v: string): void } })._token.set('abc');
  });

  it('añade el token a las peticiones de la API', () => {
    http.get(`${environment.apiUrl}/tests`).subscribe();
    expect(ctrl.expectOne(`${environment.apiUrl}/tests`).request.headers.get('Authorization')).toBe(
      'Bearer abc',
    );
  });

  it('no añade el token al login ni a URLs ajenas', () => {
    http.post(`${environment.apiUrl}/auth/login`, {}).subscribe();
    http.get('https://otro.dominio/x').subscribe();
    expect(ctrl.expectOne(`${environment.apiUrl}/auth/login`).request.headers.has('Authorization')).toBe(false);
    expect(ctrl.expectOne('https://otro.dominio/x').request.headers.has('Authorization')).toBe(false);
  });

  it('cierra la sesión ante un 401', () => {
    http.get(`${environment.apiUrl}/tests`).subscribe({ error: () => undefined });
    ctrl.expectOne(`${environment.apiUrl}/tests`).flush(null, { status: 401, statusText: 'x' });
    expect(auth.autenticado()).toBe(false);
  });
});
