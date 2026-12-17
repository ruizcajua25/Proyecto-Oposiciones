import { CanActivateFn, Router, Routes } from '@angular/router';
import { inject } from '@angular/core';
import { HomePage } from './pages/home-page/home-page';

const authGuard: CanActivateFn = (route) => {
  const router = inject(Router);
  const storedUser = localStorage.getItem('user');

  if (!storedUser) {
    return router.createUrlTree(['/login']);
  }

  try {
    const user = JSON.parse(storedUser);
    const roles = route.data['roles'] as string[] | undefined;

    if (roles?.length && !roles.includes(user.role)) {
      return router.createUrlTree(['/']);
    }

    return true;
  } catch {
    localStorage.removeItem('user');
    return router.createUrlTree(['/login']);
  }
};

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: HomePage },
  {
    path: 'registro',
    loadComponent: () => import('./pages/registro-page/registro-page').then((m) => m.RegistroPage),
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/login-page/login-page').then((m) => m.LoginPage),
  },
  {
    path: 'etiquetas',
    loadComponent: () =>
      import('./pages/etiquetas-page/etiquetas-page').then((m) => m.EtiquetasPage),
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
  },
  {
    path: 'tests',
    loadComponent: () => import('./pages/tests-page/tests-page').then((m) => m.TestsPage),
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
  },
  {
    path: 'tests/nuevo',
    loadComponent: () =>
      import('./pages/test-form-page/test-form-page').then((m) => m.TestFormPage),
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
  },
  {
    path: 'tests/:id/editar',
    loadComponent: () =>
      import('./pages/test-form-page/test-form-page').then((m) => m.TestFormPage),
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
  },
    {
    path: 'admin/tests/:id/preguntas',
    loadComponent: () =>
      import('./pages/test-preguntas/test-preguntas').then((m) => m.TestPreguntasPage),
    canActivate: [adminGuard],
  },
];
