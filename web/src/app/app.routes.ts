import { Routes } from '@angular/router';
import { HomePage } from './pages/home-page/home-page';
import { LandingPage } from './pages/landing-page/landing-page';
import { authGuard } from './core/guards/auth.guard/auth.guard';
import { autenticadoMatch, guestGuard } from './core/guards/guest.guard';

export const routes: Routes = [
  // «/»: con sesión es el inicio (USER) o el resumen (ADMIN); sin sesión, la página de entrada pública.
  { path: '', pathMatch: 'full', canMatch: [autenticadoMatch], component: HomePage },
  { path: '', pathMatch: 'full', component: LandingPage },
  {
    path: 'registro',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/registro-page/registro-page').then((m) => m.RegistroPage),
  },
  {
    path: 'login',
    canActivate: [guestGuard],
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
    path: 'preguntas',
    loadComponent: () =>
      import('./pages/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
  },
  {
    path: 'preguntas/nueva',
    loadComponent: () =>
      import('./pages/pregunta-form-page/pregunta-form-page').then((m) => m.PreguntaFormPage),
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
  },
  {
    path: 'preguntas/:id/editar',
    loadComponent: () =>
      import('./pages/pregunta-form-page/pregunta-form-page').then((m) => m.PreguntaFormPage),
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
    data: { roles: ['USER'] }, // el ADMIN no realiza tests: no tiene historial
  },
  {
    path: 'historial/:id',
    loadComponent: () =>
      import('./pages/resultado-page/resultado-page').then((m) => m.ResultadoPage),
    canActivate: [authGuard],
    data: { roles: ['USER'] }, // el ADMIN no realiza tests: no tiene historial
  },
  {
    path: 'catalogo',
    loadComponent: () =>
      import('./pages/catalogo-tests-page/catalogo-tests-page').then((m) => m.CatalogoTestsPage),
    canActivate: [authGuard],
    data: { roles: ['USER', 'ADMIN'] },
  },
  {
    path: 'realizaciones/:id',
    loadComponent: () =>
      import('./pages/realizar-test-page/realizar-test-page').then((m) => m.RealizarTestPage),
    canActivate: [authGuard],
    data: { roles: ['USER', 'ADMIN'] },
  },
   {
    path: 'realizaciones/:id/repaso',
    loadComponent: () =>
      import('./pages/repaso-page/repaso-page').then((m) => m.RepasoPage),
    canActivate: [authGuard],
    data: { roles: ['USER', 'ADMIN'] },
  },
  {
    path: 'repaso',
    loadComponent: () =>
      import('./pages/repaso-page/repaso-page').then((m) => m.RepasoPage),
    canActivate: [authGuard],
    data: { roles: ['USER', 'ADMIN'] },
  },
  {
    path: 'realizaciones/:id/resultado',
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
   {
    path: 'estadisticas',
    loadComponent: () =>
      import('./pages/estadisticas-page/estadisticas-page').then((m) => m.EstadisticasPage),
    canActivate: [authGuard],
    data: { roles: ['USER'] }, // RN-02: las estadísticas son del USER (solo cuentan sus realizaciones)
  },
  { path: '**', redirectTo: '' },
];
