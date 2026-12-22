import { HttpClient } from '@angular/common/http';
import { computed, inject, Service, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

export type Rol = 'USER' | 'ADMIN';

export interface RegistroRequest {
  username: string;
  email: string;
  password: string;
}

export interface Usuario {
  id: number;
  username: string;
  email: string;
  rol: Rol;
  fechaCreacion: string;
}

export interface CambioPasswordRequest {
  passwordActual: string;
  passwordNueva: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  expiraEn: string;
  usuario: Usuario;
}

interface Sesion {
  token: string;
  expiraEn: string;
  usuario: Usuario;
}

const CLAVE_SESION = 'oposiciones.sesion';

/**
 * Sesión del usuario: guarda el token JWT, el usuario y su rol (en localStorage para sobrevivir
 * a recargas). T-12 usa `token()` en el interceptor y `rol()` / `esAdmin()` en guards y menú.
 */
@Service()
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly _token = signal<string | null>(null);
  readonly token = this._token.asReadonly();
  readonly usuario = signal<Usuario | null>(null);
  readonly rol = signal<Rol | null>(null);
  readonly esAdmin = computed(() => this.rol() === 'ADMIN');
  readonly autenticado = computed(() => this._token() !== null);

  constructor() {
    this.restaurarSesion();
  }

  registrar(datos: RegistroRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${environment.apiUrl}/auth/register`, datos);
  }

  /** `username` admite nombre de usuario o email. Guarda la sesión si las credenciales son válidas. */
  login(credenciales: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/login`, credenciales)
      .pipe(tap((r) => this.iniciarSesion(r)));
  }

  /** Requiere sesión (el interceptor añade el token). Responde 204 sin cuerpo. */
  cambiarPassword(datos: CambioPasswordRequest): Observable<void> {
    return this.http.put<void>(`${environment.apiUrl}/auth/password`, datos);
  }

  logout(): void {
    this._token.set(null);
    this.usuario.set(null);
    this.rol.set(null);
    localStorage.removeItem(CLAVE_SESION);
  }

  private iniciarSesion(r: LoginResponse): void {
    this._token.set(r.token);
    this.usuario.set(r.usuario);
    this.rol.set(r.usuario.rol);
    const sesion: Sesion = { token: r.token, expiraEn: r.expiraEn, usuario: r.usuario };
    localStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
  }

  private restaurarSesion(): void {
    const crudo = localStorage.getItem(CLAVE_SESION);
    if (!crudo) {
      return;
    }
    try {
      const s = JSON.parse(crudo) as Sesion;
      if (!s.token || !s.usuario || new Date(s.expiraEn).getTime() <= Date.now()) {
        throw new Error('sesión caducada o incompleta');
      }
      this._token.set(s.token);
      this.usuario.set(s.usuario);
      this.rol.set(s.usuario.rol);
    } catch {
      localStorage.removeItem(CLAVE_SESION);
    }
  }
}
