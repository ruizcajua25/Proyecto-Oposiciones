import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { AuthService, Rol } from '../../core/services/auth.service';

interface Opcion {
  texto: string;
  ruta: string;
  roles: Rol[];
}

// Mantener los roles de cada opción alineados con `data.roles` de la ruta en app.routes.ts.
const OPCIONES: Opcion[] = [
  { texto: 'Tests', ruta: '/tests', roles: ['USER', 'ADMIN'] },
  { texto: 'Preguntas', ruta: '/preguntas', roles: ['ADMIN'] },
  { texto: 'Etiquetas', ruta: '/etiquetas', roles: ['ADMIN'] },
];

@Component({
  imports: [RouterLink, RouterLinkActive, NgbCollapse],
  selector: 'app-menu',
  templateUrl: './menu.html',
  styleUrl: './menu.css',
})
export class Menu {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly colapsado = signal(true);

  // Se recalcula solo cuando cambia el rol de la sesión (login, logout o 401).
  protected readonly opciones = computed(() => {
    const rol = this.auth.rol();
    return rol ? OPCIONES.filter((opcion) => opcion.roles.includes(rol)) : [];
  });

  protected cerrarSesion(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}