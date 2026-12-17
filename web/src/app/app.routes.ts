import { Routes } from '@angular/router';
import { HomePage } from './pages/home-page/home-page';
import { authGuard } from './core/guards/auth.guard/auth.guard';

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
    path: 'cuenta/password',
    loadComponent: () =>
      import('./pages/cambiar-password-page/cambiar-password-page').then(
        (m) => m.CambiarPasswordPage,
      ),
    canActivate: [authGuard], // cualquier usuario con sesión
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
    data: { roles: ['USER', 'ADMIN'] },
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
    path: 'historial',
    loadComponent: () =>
      import('./pages/historial-page/historial-page').then((m) => m.HistorialPage),
    canActivate: [authGuard],
    data: { roles: ['USER', 'ADMIN'] },
  },
  {
    path: 'historial/:id',
    loadComponent: () =>
      import('./pages/resultado-page/resultado-page').then((m) => m.ResultadoPage),
    canActivate: [authGuard],
    data: { roles: ['USER', 'ADMIN'] },
  },
    {
    path: 'admin/tests/:id/preguntas',
    loadComponent: () =>
      import('./pages/test-preguntas/test-preguntas').then((m) => m.TestPreguntasPage),
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
  },
];
