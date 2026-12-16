import { HttpClient } from '@angular/common/http';
import { computed, inject, Service, signal } from '@angular/core';
import { Observable } from 'rxjs';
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

/**
 * PROVISIONAL (T-16) en lo de la sesión: T-11 (login) debe rellenar `rol` al iniciar sesión y
 * limpiarlo al cerrarla; hay que mantener `rol` y `esAdmin`, o actualizar los usos.
 */
@Service()
export class AuthService {
  private readonly http = inject(HttpClient);

  readonly rol = signal<Rol | null>(null);
  readonly esAdmin = computed(() => this.rol() === 'ADMIN');

  registrar(datos: RegistroRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${environment.apiUrl}/auth/register`, datos);
  }
}