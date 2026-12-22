import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService, Usuario } from '../../core/services/auth.service';
import { Menu } from './menu';

describe('Menu', () => {
  function crear(rol: 'USER' | 'ADMIN' | null) {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [Menu],
      providers: [provideRouter([]), provideHttpClient()],
    });
    const auth = TestBed.inject(AuthService);
    if (rol) {
      const usuario: Usuario = { id: 1, username: 'ana', email: 'a@e.com', rol, fechaCreacion: '' };
      auth.usuario.set(usuario);
      auth.rol.set(rol);
      (auth as unknown as { _token: { set(v: string): void } })._token.set('t');
    }
    const fixture = TestBed.createComponent(Menu);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('no muestra nada sin sesión', () => {
    expect(crear(null).querySelector('nav')).toBeNull();
  });

it('USER ve Catálogo de tests y Estadísticas, y no Etiquetas; ambos ven cambiar contraseña', () => {
  const el = crear('USER');
  expect(el.textContent).toContain('Catálogo de tests');
  expect(el.textContent).toContain('Estadísticas');
  expect(el.textContent).not.toContain('Etiquetas');
  expect(el.textContent).toContain('Cambiar contraseña');
});

  it('ADMIN ve Etiquetas', () => {
    expect(crear('ADMIN').textContent).toContain('Etiquetas');
  });

  it('ADMIN no ve el historial (no realiza tests) y USER sí', () => {
    const admin = crear('ADMIN');
    expect(admin.querySelector('a[href="/historial"]')).toBeNull();
    TestBed.resetTestingModule();
    expect(crear('USER').querySelector('a[href="/historial"]')).not.toBeNull();
  });
});
