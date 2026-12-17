import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, Rol } from '../../services/auth.service';

/**
 * Protege rutas privadas. Sin sesión → /login. Si la ruta declara `data: { roles: [...] }` y el
 * rol del usuario no está en la lista → /tests. Sin `data.roles`, vale cualquier usuario con sesión.
 */
export const authGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.autenticado()) {
    return router.createUrlTree(['/login']);
  }

  const rolesPermitidos = route.data['roles'] as Rol[] | undefined;
  const rol = auth.rol();
  if (rolesPermitidos && (rol === null || !rolesPermitidos.includes(rol))) {
    return router.createUrlTree(['/tests']);
  }

  return true;
};