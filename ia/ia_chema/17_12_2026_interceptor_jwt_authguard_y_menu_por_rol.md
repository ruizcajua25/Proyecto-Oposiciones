# Web: interceptor JWT, AuthGuard y menú por rol (T-12)

Conversación con Claude (17/12/2026, 10:31). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas, errores menores de 1–2 líneas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. Se conserva el diagnóstico real del estado del repositorio (qué ofrecía ya `AuthService` y qué contradecía el `TODO` del login).

---

## Usuario

Ya realicé la tarea anterior y ahora estoy en la tarjeta 12. Te paso el prompt de lo que hay que hacer junto con el proyecto actualizado.

---

## Claude

Este mensaje ha llegado sin el prompt de la tarjeta 12 y sin archivos adjuntos. Pido de nuevo el texto del prompt con sus requisitos y criterios de aceptación y el ZIP del proyecto actualizado (y el de clase si el prompt lo pide), para comprobar el estado real de `/web` y `/api` en lugar de basarme en lo que se vio días antes.

---

## Usuario

Soy Chema y debo completar la tarjeta **[T-12] Interceptor JWT, AuthGuard y menú por rol** (issue #17) en `/web`. Adjunto `Proyecto-Oposiciones.zip` (estado actual con `core/guards/`, `core/interceptors/`, `core/services/`, `pages/`, `components/`, `shared/`, y lo ya implementado: `auth.service.ts`, `app.config.ts`, `app.routes.ts`, `login-page`, `registro-page`, `etiquetas-page`…) y la captura de la tarjeta.

**Requisitos y criterios de aceptación:**
- **Interceptor JWT (`core/interceptors/`):** añadir `Authorization: Bearer <token>` a las peticiones a la API (`environment.apiUrl`), excluyendo las rutas públicas (login y registro).
- **Manejo de `401`:** si la API responde 401, limpiar la sesión y redirigir al login.
- **`AuthGuard` por rol (`core/guards/`):** proteger las rutas privadas de `app.routes.ts` comprobando autenticación y rol (`USER` / `ADMIN`). Un `USER` que acceda por URL a una página de `ADMIN` debe ser redirigido.
- **Menú dinámico por rol (`components/`):** mostrar solo las opciones permitidas según el estado de sesión (no autenticado, `USER` o `ADMIN`).

**Instrucciones:**
1. Inspeccionar `auth.service.ts`, `app.config.ts`, `app.routes.ts`, `app.ts`, `app.html`, `environment.ts` y las páginas `login-page`, `registro-page` y `etiquetas-page` para respetar estilo y convenciones.
2. Sintaxis funcional moderna: `HttpInterceptorFn` + `withInterceptors([...])`, `CanActivateFn`, `inject(...)`, `Router`, componentes *standalone*, `@if` / `@for`, al nivel de `pmdm26.zip` y sin librerías externas.
3. Explicar cada decisión: cómo se evita enviar el token en rutas públicas, cómo se gestiona el 401 con RxJS (`catchError` y `throwError`), cómo se pasan los roles al guard (`data: { roles: [...] }`) y cómo se actualiza el menú en tiempo real.
4. Entrega: rutas exactas de cada archivo, código completo, ajustes en `auth.service.ts` si faltan métodos y una checklist de verificación manual de los 4 criterios.

---

## Claude

La T-12 está escrita en la rama de la tarjeta. Verificación: el compilador de Angular (`ngc`) pasa sin errores sobre la app y los specs, incluidas las plantillas con `strict templates` (se comprobó que detecta errores provocando uno a propósito en `menu.html`). **No** se pudo ejecutar `ng build` ni `ng test` (el `node_modules` venía instalado desde Windows y su `esbuild` no arranca en Linux) ni probar el flujo en un navegador.

**`AuthService` no necesita cambios:** ya tiene `token()`, `usuario`, `rol`, `esAdmin`, `autenticado` y `logout()`, todo con *signals*.

### Paso 1: archivos (rutas dentro de `web/src/app/`)

| Archivo | Acción |
|---|---|
| `core/interceptors/auth.interceptor.ts` | nuevo |
| `core/guards/auth.guard.ts` | nuevo |
| `components/menu/menu.ts` y `menu.html` | nuevos |
| `app.config.ts`, `app.routes.ts`, `app.ts`, `app.html`, `app.spec.ts` | modificados |
| `pages/home-page/home-page.ts` y `home-page.html` | modificados |

El CLI ya no genera el nombre `auth.guard.ts` (genera `auth-guard.ts`), así que interceptor y guard se crean a mano. El menú sí se puede generar con `ng generate component components/menu --skip-tests` y sustituir su contenido (borrando `menu.css`, que no se usa).

### Paso 2: el interceptor

```ts
import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';

// Endpoints de la API que no necesitan sesión: no llevan token ni cierran sesión si fallan.
const RUTAS_PUBLICAS = [`${environment.apiUrl}/auth/login`, `${environment.apiUrl}/auth/register`];

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const esDeLaApi = req.url.startsWith(environment.apiUrl);
  const esPublica = RUTAS_PUBLICAS.some((ruta) => req.url.startsWith(ruta));
  if (!esDeLaApi || esPublica) {
    return next(req);
  }

  const token = auth.token();
  const reqConToken = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(reqConToken).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        auth.logout();
        router.navigate(['/login']);
      }
      return throwError(() => error);
    }),
  );
};
```

**Decisiones:**
1. Es una función (`HttpInterceptorFn`), como `tmdbApiKeyInterceptor` en `tmdb-app` de clase. Usa `inject()` y `req.clone()` porque la petición es inmutable.
2. **Solo la API recibe el token:** `req.url.startsWith(environment.apiUrl)` evita que el JWT viaje a un servidor de terceros, y la URL sale únicamente de `environment`.
3. **Las rutas públicas salen antes de tocar nada:** no se envía un token que no hace falta y, como la API valida con `oauth2ResourceServer`, Spring valida cualquier `Bearer` que reciba aunque la ruta sea `permitAll`, por lo que un token caducado en el login podría devolver 401 y bloquear el acceso.
4. **El 401 de un login fallido no cierra sesión ni redirige:** al salir antes del `catchError`, llega intacto a `LoginPage`, que muestra «Usuario o contraseña incorrectos».
5. **`catchError` + `throwError`:** si el status es 401 se limpia la sesión y se va a `/login`; después se relanza el error con `throwError(() => error)` para que el `subscribe` del componente sepa que falló.

### Paso 3: el guard

```ts
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, Rol } from '../services/auth.service';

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
```

**Decisiones:** un único guard para todas las rutas privadas, con los roles pasados por ruta mediante `data: { roles: ['ADMIN'] }`; devuelve un `UrlTree` (lo que recomienda Angular) en lugar de llamar a `navigate()`; dos redirecciones distintas (sin sesión → `/login`, `USER` en página de ADMIN → `/tests`, porque sí está autenticado); y el guard es solo comodidad: la seguridad real está en la API (`@PreAuthorize`, que devuelve 403).

### Paso 4: rutas y configuración

**`app.config.ts`** (3 líneas):
```ts
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from './core/interceptors/auth.interceptor';
// ...
    provideHttpClient(withInterceptors([authInterceptor])), // añade el JWT y gestiona el 401
```

**`app.routes.ts`:**
```ts
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { HomePage } from './pages/home-page/home-page';

export const routes: Routes = [
  // Públicas
  { path: '', pathMatch: 'full', component: HomePage },
  {
    path: 'registro',
    loadComponent: () => import('./pages/registro-page/registro-page').then((m) => m.RegistroPage),
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/login-page/login-page').then((m) => m.LoginPage),
  },
  // Privadas: cualquier usuario con sesión
  {
    path: 'tests',
    loadComponent: () => import('./pages/tests-page/tests-page').then((m) => m.TestsPage),
    canActivate: [authGuard],
  },
  // Privadas: solo ADMIN
  {
    path: 'etiquetas',
    loadComponent: () =>
      import('./pages/etiquetas-page/etiquetas-page').then((m) => m.EtiquetasPage),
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
];
```

El `TODO(T-12)` que había en `login` decía que se le pusiera el `AuthGuard`; eso haría el login inaccesible para quien no tiene sesión, así que no se ha puesto.

### Paso 5: el menú y su integración

**`components/menu/menu.ts`:**
```ts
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
  { texto: 'Etiquetas', ruta: '/etiquetas', roles: ['ADMIN'] },
];

@Component({
  imports: [RouterLink, RouterLinkActive, NgbCollapse],
  selector: 'app-menu',
  templateUrl: './menu.html',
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
```

**`components/menu/menu.html`:**
```html
<nav class="navbar navbar-expand-lg bg-body-tertiary" aria-label="Navegación principal">
  <div class="container">
    <a class="navbar-brand" routerLink="/">Aula Opositora</a>
    <button
      class="navbar-toggler"
      type="button"
      (click)="colapsado.set(!colapsado())"
      [attr.aria-expanded]="!colapsado()"
      aria-controls="menu-principal"
      aria-label="Mostrar u ocultar navegación"
    >
      <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="menu-principal" [ngbCollapse]="colapsado()">
      <ul class="navbar-nav me-auto mb-2 mb-lg-0">
        @for (opcion of opciones(); track opcion.ruta) {
          <li class="nav-item">
            <a
              class="nav-link"
              [routerLink]="opcion.ruta"
              routerLinkActive="active"
              ariaCurrentWhenActive="page"
            >
              {{ opcion.texto }}
            </a>
          </li>
        }
      </ul>

      <div class="d-flex align-items-center gap-2">
        @if (auth.usuario(); as usuario) {
          <span class="navbar-text">{{ usuario.username }} · {{ usuario.rol }}</span>
          <button type="button" class="btn btn-sm btn-outline-secondary" (click)="cerrarSesion()">
            Cerrar sesión
          </button>
        } @else {
          <a class="btn btn-sm btn-outline-primary" routerLink="/login">Iniciar sesión</a>
          <a class="btn btn-sm btn-primary" routerLink="/registro">Crear cuenta</a>
        }
      </div>
    </div>
  </div>
</nav>
```

**`app.ts`** pasa a `imports: [RouterOutlet, Menu]` (sin el import de `signal` que no se usaba) y **`app.html`** queda con `<app-menu />` y `<router-outlet />`.

**Cómo se actualiza el menú en tiempo real:** `AuthService` guarda la sesión en *signals* y `opciones` es un `computed` que lee `auth.rol()`. Al hacer login se rellena `rol`, al hacer logout o recibir un 401 se pone a `null` y el menú se repinta solo: no hay `subscribe` ni eventos. El estilo sigue el navbar de `tmdb-app` (Bootstrap, `ngbCollapse` y `routerLinkActive`).

**Cambios menores obligados:**
- `app.spec.ts`: añadir `providers: [provideHttpClient(), provideRouter([])]`; sin ello `should create the app` fallaría porque el menú inyecta `AuthService`, que necesita `HttpClient`.
- `home-page.html` y `home-page.ts`: quitar los dos enlaces provisionales («hasta que T-12 cree el menú») y el import de `RouterLink`.

### Paso 6: checklist manual

Con la API arrancada y `ng serve`, usuarios de dev `admin` / `Admin1234` y `user` / `User1234`, y DevTools abierto:

1. **Las peticiones llevan el token; las públicas no:** en *Network*, la petición `login` no lleva `Authorization`; `tests` o `etiquetas` llevan `Authorization: Bearer eyJ...`.
2. **Un USER que entra por URL a una página de ADMIN es redirigido:** como `user`, abrir `/etiquetas` y `/tests/nuevo` debe llevar a `/tests`; sin sesión, `/tests` debe llevar a `/login`.
3. **El menú de cada rol muestra solo sus opciones:** sin sesión, «Iniciar sesión» y «Crear cuenta»; `user`, «Tests» y «Cerrar sesión»; `admin`, «Tests» y «Etiquetas». Al cerrar sesión cambia al instante.
4. **Un 401 limpia la sesión y lleva al login:** en *Application → Local Storage*, clave `oposiciones.sesion`, cambiar el `token` por un texto inventado sin tocar `expiraEn`, navegar a `/tests` sin recargar: se debe acabar en `/login` y la clave debe desaparecer. Una contraseña incorrecta en el login sigue mostrando su mensaje sin redirigir.

### Decisiones que confirmar con el equipo

1. **`/etiquetas` solo para ADMIN:** la página de Fran tiene una rama de solo lectura para USER, pero RN-02 dice que ADMIN gestiona las etiquetas y el menú de USER no la ofrece. Si Fran quiere que el USER la vea, se cambia `roles` en `OPCIONES` y se quita el `data` de esa ruta.
2. **El `login-page` ya trae su propia cabecera** (diseño de Figma): con el menú global se verán dos barras en `/login`. Es una decisión de diseño con Juan; si se decide ocultar el menú ahí, hay que cambiar `app.ts`.
3. **Los 403 de la API** (un USER llamando a un endpoint de ADMIN) quedan fuera de esta tarjeta y no se gestionan en el interceptor.
4. **Al cambiar el rol de una ruta hay que tocar dos sitios:** `data.roles` en `app.routes.ts` y `OPCIONES` en `menu.ts`.

Antes de la PR hay que ejecutar `ng build --configuration production` y `ng test`, que no se pudieron comprobar. La PR se abre como `[T-12] Interceptor JWT, AuthGuard y menú por rol` con `Closes #17`, avisando en el chat de que se ha tocado `app.routes.ts`, que es un fichero compartido.
