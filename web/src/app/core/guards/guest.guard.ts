import { inject } from '@angular/core';
import { CanActivateFn, CanMatchFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** Rutas solo para visitantes (login, registro): con sesión iniciada se redirige a «/». */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.autenticado() ? inject(Router).createUrlTree(['/']) : true;
};

/** Permite cargar la ruta solo si hay sesión (para que «/» sea el panel o la página pública). */
export const autenticadoMatch: CanMatchFn = () => inject(AuthService).autenticado();
