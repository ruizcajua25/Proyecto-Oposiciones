import { NgOptimizedImage } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService, Rol } from '../../core/services/auth.service';

interface Opcion {
  texto: string;
  ruta: string;
  icono: string;
  roles: Rol[];
  exacta?: boolean;
}

interface Seccion {
  titulo: string;
  opciones: Opcion[];
}

// Mantener los roles de cada opción alineados con `data.roles` de la ruta en app.routes.ts.
// Secciones y títulos según el diseño de Figma (menú lateral USER / ADMIN).
const SECCIONES: Record<Rol, Seccion[]> = {
  USER: [
    {
      titulo: 'Mi espacio',
      opciones: [
        { texto: 'Inicio', ruta: '/', icono: 'home', roles: ['USER'], exacta: true },
        { texto: 'Catálogo de tests', ruta: '/catalogo', icono: 'book', roles: ['USER'] },
        { texto: 'Tests de práctica', ruta: '/tests', icono: 'test', roles: ['USER'] },
        { texto: 'Mi progreso', ruta: '/historial', icono: 'chart', roles: ['USER'] },
      ],
    },
    {
      titulo: 'Cuenta',
      opciones: [
        { texto: 'Cambiar contraseña', ruta: '/cuenta/password', icono: 'user', roles: ['USER'] },
      ],
    },
  ],
  ADMIN: [
    {
      titulo: 'Panel',
      opciones: [{ texto: 'Resumen', ruta: '/', icono: 'grid', roles: ['ADMIN'], exacta: true }],
    },
    {
      titulo: 'Contenidos',
      opciones: [
        { texto: 'Tests', ruta: '/tests', icono: 'test', roles: ['ADMIN'] },
        { texto: 'Preguntas', ruta: '/preguntas', icono: 'book', roles: ['ADMIN'] },
        { texto: 'Etiquetas', ruta: '/etiquetas', icono: 'bank', roles: ['ADMIN'] },
      ],
    },
    {
      titulo: 'Gestión',
      opciones: [
        { texto: 'Historial', ruta: '/historial', icono: 'chart', roles: ['ADMIN'] },
        { texto: 'Cambiar contraseña', ruta: '/cuenta/password', icono: 'users', roles: ['ADMIN'] },
      ],
    },
  ],
};

@Component({
  imports: [RouterLink, RouterLinkActive, NgOptimizedImage],
  selector: 'app-menu',
  templateUrl: './menu.html',
  styleUrl: './menu.css',
  host: {
    '[class.menu-admin]': 'esAdmin()',
    '[class.menu-contraido]': 'contraido()',
  },
})
export class Menu {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly contraido = signal(false);
  protected readonly esAdmin = computed(() => this.auth.rol() === 'ADMIN');

  // Se recalcula solo cuando cambia el rol de la sesión (login, logout o 401).
  protected readonly secciones = computed(() => {
    const rol = this.auth.rol();
    return rol ? SECCIONES[rol] : [];
  });

  protected readonly carpetaIconos = computed(() => (this.esAdmin() ? 'admin' : 'user'));

  protected cerrarSesion(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
