import { computed, Service, signal } from '@angular/core';

export type Rol = 'USER' | 'ADMIN';

/**
 * PROVISIONAL (T-16). Solo expone lo que necesita la gestión de etiquetas: el rol de la sesión.
 * T-11 (login) debe rellenar `rol` al iniciar sesión y limpiarlo al cerrarla; al sustituir este
 * fichero hay que mantener `rol` y `esAdmin`, o actualizar los usos.
 */
@Service()
export class AuthService {
  readonly rol = signal<Rol | null>(null);
  readonly esAdmin = computed(() => this.rol() === 'ADMIN');
}
