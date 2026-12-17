import { Routes } from '@angular/router';
import { adminGuard } from './core/guards/admin.guard';
import { HomePage } from './pages/home-page/home-page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: HomePage },
  {
    path: 'registro',
    loadComponent: () => import('./pages/registro-page/registro-page').then((m) => m.RegistroPage),
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/login-page/login-page').then((m) => m.LoginPage),
    // TODO(T-12): añadir canActivate con el AuthGuard (cualquier usuario autenticado).
  },
  {
    path: 'etiquetas',
    loadComponent: () =>
      import('./pages/etiquetas-page/etiquetas-page').then((m) => m.EtiquetasPage),
  },
  {
    path: 'tests',
    loadComponent: () => import('./pages/tests-page/tests-page').then((m) => m.TestsPage),
    // TODO(T-12): canActivate con el AuthGuard (cualquier usuario autenticado).
  },
  {
    path: 'tests/nuevo',
    loadComponent: () =>
      import('./pages/test-form-page/test-form-page').then((m) => m.TestFormPage),
    // TODO(T-12): canActivate con el AuthGuard exigiendo rol ADMIN.
  },
  {
    path: 'tests/:id/editar',
    loadComponent: () =>
      import('./pages/test-form-page/test-form-page').then((m) => m.TestFormPage),
    // TODO(T-12): canActivate con el AuthGuard exigiendo rol ADMIN.
  },
    {
    path: 'admin/tests/:id/preguntas',
    loadComponent: () =>
      import('./pages/test-preguntas/test-preguntas').then((m) => m.TestPreguntasPage),
    canActivate: [adminGuard],
  },
];
