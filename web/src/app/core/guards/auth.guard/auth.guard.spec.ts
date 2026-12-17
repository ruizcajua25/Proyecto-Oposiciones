import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, provideRouter, Router, UrlTree } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { authGuard } from './auth.guard';

describe('authGuard', () => {
  function ejecutar(rol: 'USER' | 'ADMIN' | null, roles?: string[]) {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient()] });
    const auth = TestBed.inject(AuthService);
    if (rol) {
      auth.rol.set(rol);
      (auth as unknown as { _token: { set(v: string): void } })._token.set('t');
    }
    const ruta = { data: roles ? { roles } : {} } as unknown as ActivatedRouteSnapshot;
    const r = TestBed.runInInjectionContext(() => authGuard(ruta, {} as never)) as boolean | UrlTree;
    return r instanceof UrlTree ? TestBed.inject(Router).serializeUrl(r) : r;
  }

  it('sin sesión redirige a /login', () => {
    expect(ejecutar(null)).toBe('/login');
  });

  it('con sesión y sin roles exigidos deja pasar', () => {
    expect(ejecutar('USER')).toBe(true);
  });

  it('con rol insuficiente redirige a /tests', () => {
    expect(ejecutar('USER', ['ADMIN'])).toBe('/tests');
  });

  it('con el rol exigido deja pasar', () => {
    expect(ejecutar('ADMIN', ['ADMIN'])).toBe(true);
  });
});
