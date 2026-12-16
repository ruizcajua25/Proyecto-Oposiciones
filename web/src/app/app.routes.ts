import { Routes } from '@angular/router';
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
];
