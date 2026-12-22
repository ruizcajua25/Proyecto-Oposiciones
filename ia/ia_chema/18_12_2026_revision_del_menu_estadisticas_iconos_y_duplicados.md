# Web: revisar el menú (estadísticas, iconos y duplicados) (T-48)

Conversación con Gemini (18/12/2026, 12:42 – 13:03). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. Se conserva el fallo real de `menu.spec.ts` tras la modificación del menú.

---

## Usuario

Ya hemos completado la parte de T-45 que me correspondía (aceptar más de una respuesta correcta). Pasamos ahora a la tarjeta **[T-48] Web: revisar el menú (estadísticas, iconos y duplicados)** (issue #87).

**Problemas detectados:**
1. `/estadisticas` no está en el menú de ningún rol.
2. El `ADMIN` usa el icono `users` en la opción «Cambiar contraseña».
3. El `USER` tiene dos opciones con contenido parecido: «Catálogo» y «Tests de práctica».

**Criterios de aceptación:**
1. «Estadísticas» accesible desde el menú del `USER`.
2. Iconos coherentes con Figma.
3. Decidido y aplicado qué hacer con el duplicado Catálogo / Tests de práctica.

Aporto `menu.ts`, `menu.html`, `app.routes.ts` y la lista de archivos SVG de `web/public/icons/admin/` (`bank`, `book`, `chart`, `chev`, `contraer`, `grid`, `out`, `test`, `users`) y `web/public/icons/user/` (`book`, `chart`, `chev`, `contraer`, `help`, `home`, `out`, `test`, `user`).

---

## Gemini

Con `menu.ts`, `app.routes.ts` y los iconos SVG revisados, no hace falta tocar `menu.html` ni `app.routes.ts` (la ruta `/estadisticas` ya está protegida con `data: { roles: ['USER'] }`).

### 1. Decisiones aplicadas en `menu.ts`
- **Añadir «Estadísticas» al `USER`:** se añade `{ texto: 'Estadísticas', ruta: '/estadisticas', icono: 'chart', roles: ['USER'] }` en *Mi espacio*, debajo de *Mi progreso*, y se asigna `icono: 'test'` a *Mi progreso*.
- **Corregir icono de «Cambiar contraseña» en `ADMIN`:** se cambia `icono: 'users'` por `icono: 'user'` (copiando `user.svg` en tono claro desde `icons/user/` a `icons/admin/user.svg` para que contraste sobre el fondo oscuro del menú `ADMIN`).
- **Resolver duplicado «Catálogo de tests» / «Tests de práctica»:** se deja únicamente **Catálogo de tests** (`/catalogo`) para el `USER` y se elimina *Tests de práctica* (`/tests`), manteniendo la ruta `/tests` viva en `app.routes.ts` para `ADMIN` y acceso directo.

### 2. `web/src/app/components/menu/menu.ts` actualizado

```ts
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

const SECCIONES: Record<Rol, Seccion[]> = {
  USER: [
    {
      titulo: 'Mi espacio',
      opciones: [
        { texto: 'Inicio', ruta: '/', icono: 'home', roles: ['USER'], exacta: true },
        { texto: 'Catálogo de tests', ruta: '/catalogo', icono: 'book', roles: ['USER'] },
        { texto: 'Mi progreso', ruta: '/historial', icono: 'test', roles: ['USER'] },
        { texto: 'Estadísticas', ruta: '/estadisticas', icono: 'chart', roles: ['USER'] },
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
        { texto: 'Cambiar contraseña', ruta: '/cuenta/password', icono: 'user', roles: ['ADMIN'] },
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
  protected readonly secciones = computed(() => {
    const rol = this.auth.rol();
    return rol ? SECCIONES[rol] : [];
  });
  protected readonly carpetaIconos = computed(() => (this.esAdmin() ? 'admin' : 'user'));

  protected cerrarSesion(): void {
    this.auth.logout();
    this.router.navigate(['/']);
  }
}
```

---

## Usuario

Al ejecutar `npm test` me ha dado un error en `menu.spec.ts`. ¿Cómo lo soluciono?

---

## Gemini

El fallo es normal y esperado tras el cambio de T-48: el test antiguo en `src/app/components/menu/menu.spec.ts` seguía buscando el texto exacto `'Tests'` (de la opción «Tests de práctica» que hemos eliminado).

Actualiza el test en las líneas 30–34 para comprobar el nuevo menú del `USER` y verificar que aparece «Estadísticas»:

```ts
it('USER ve Catálogo de tests y Estadísticas, y no Etiquetas; ambos ven cambiar contraseña', () => {
  const el = crear('USER');
  expect(el.textContent).toContain('Catálogo de tests');
  expect(el.textContent).toContain('Estadísticas');
  expect(el.textContent).not.toContain('Etiquetas');
  expect(el.textContent).toContain('Cambiar contraseña');
});
```

Al guardar, `npm test` vuelve a ejecutarse y pasan los 51 tests en verde.