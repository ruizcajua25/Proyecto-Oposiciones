# Web: «Ver tests» del inicio debe llevar directamente al test (T-53)

Conversación con Gemini (18/12/2026, 13:11 – 13:32). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales.

---

## Usuario

Hemos creado nuevas tarjetas para realizar; en mi caso debo abordar la **T-53** y la **T-54**. Adjunto la captura de la tarjeta **[T-53] Web: «Ver tests» del inicio debe llevar directamente al test** (issue #100) para generar el prompt definitivo.

---

## Gemini

Prompt definitivo para la Tarjeta **[T-53] Web: «Ver tests» del inicio debe llevar directamente al test (issue #100)**:

> **Rol y Contexto:**
> Actúa como un desarrollador Senior de Angular y mentor técnico. Te adjunto los archivos de la pantalla de inicio del `USER` (`home-page.ts` y `home-page.html`) y, como referencia, los del catálogo (`catalogo-tests-page.ts` / `.html`), dentro de `/web` (Angular 22 *standalone* con Bootstrap 5), junto con las normas del equipo (`INSTRUCCIONES_EQUIPO.md`, `AGENTS.md`, `web/CLAUDE.md`).
>
> **Mi Tarea:**
> Completar la Tarjeta `[T-53] Web: «Ver tests» del inicio debe llevar directamente al test` (issue #100) en `/web`.
> - **Problema actual:** en el inicio del `USER`, cada tarjeta de la sección «Elige un test» tiene el botón «Ver tests →» con `routerLink="/catalogo"` en `home-page.html`, por lo que siempre lleva al catálogo en lugar de abrir directamente el test elegido.
> - **Criterios de aceptación:**
>   1. Cada tarjeta inicia/continúa su test llamando a `RealizacionService.iniciar` y navega a `realizaciones/:id`, igual que en el catálogo.
>   2. El texto del botón refleja claramente la acción («Empezar» / «Continuar»).
>
> **Instrucciones de Ejecución Obligatorias:**
> 1. Revisar cómo está implementada la lógica de inicio/continuación en `catalogo-tests-page.ts` y qué datos llegan a cada tarjeta en `home-page.ts`.
> 2. Modificar únicamente `home-page.ts` y `home-page.html` sin alterar el comportamiento del `ADMIN` ni del catálogo.
> 3. Reutilizar `RealizacionService.iniciar(testId)` y el mismo patrón de navegación y manejo de errores (`409` si el test está inactivo/vacío).
> 4. Entregar código completo y checklist de verificación manual.

---

## Usuario

Adjunto el contenido actual de `home-page.ts` y `home-page.html` para implementar la tarjeta **T-53** directamente.

---

## Gemini

Con `home-page.ts` y `home-page.html` ya tenemos todo lo necesario para resolver la Tarjeta **[T-53] (issue #100)**:

### Qué cambiamos y por qué
1. **En `home-page.ts`:**
   - Inyectamos `Router` para navegar a `/realizaciones/:id` tras iniciar/continuar el test.
   - Añadimos dos signals de estado:
     - `iniciando = signal<number | null>(null)` para saber qué tarjeta está cargando y evitar dobles clics.
     - `errorIniciar = signal<string | null>(null)` para mostrar un aviso claro si la API devuelve un error (`409` si el test está inactivo o sin preguntas).
   - Añadimos el método `empezar(test: Test)`: llama a `this.realizaciones.iniciar(test.id)` y navega a `['/realizaciones', r.id]` pasando `{ state: { realizacion: r } }`.
2. **En `home-page.html`:**
   - Sustituimos el `<a routerLink="/catalogo">Ver tests →</a>` de cada tarjeta del `USER` por un `<button type="button" (click)="empezar(test)" [disabled]="iniciando() !== null">`.
   - Mostramos un `alert alert-danger` justo encima del grid si `errorIniciar()` tiene mensaje.

### `home-page.ts` actualizado

```ts
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { RealizacionService } from '../../services/realizacion.service';
import { TestService } from '../../services/test.service';
import { Test, TestEstado } from '../../shared/models/test.model';

/** Inicio: «Elige un test» para el USER y «Panel de administración» para el ADMIN (Figma). */
@Component({
  imports: [RouterLink, DatePipe],
  selector: 'app-home-page',
  styleUrl: './home-page.css',
  templateUrl: './home-page.html',
})
export class HomePage implements OnInit {
  private readonly tests = inject(TestService);
  private readonly realizaciones = inject(RealizacionService);
  private readonly router = inject(Router);
  protected readonly esAdmin = inject(AuthService).esAdmin;

  protected readonly catalogo = signal<Test[]>([]);
  protected readonly estado = signal<TestEstado | null>(null);
  protected readonly realizados = signal<number | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal(false);
  protected readonly iniciando = signal<number | null>(null);
  protected readonly errorIniciar = signal<string | null>(null);

  protected readonly realizadosTexto = computed(() => String(this.realizados() ?? 0).padStart(2, '0'));

  ngOnInit(): void {
    this.tests.listar({ page: 0, size: this.esAdmin() ? 3 : 6 }).subscribe({
      next: (p) => {
        this.catalogo.set(p.content);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      },
    });
    if (this.esAdmin()) {
      this.tests.estado().subscribe({ next: (e) => this.estado.set(e), error: () => {} });
    } else {
      this.realizaciones.historial(0, 1).subscribe({
        next: (p) => this.realizados.set(p.page.totalElements),
        error: () => {},
      });
    }
  }

  protected empezar(test: Test): void {
    if (this.iniciando() !== null) return;
    this.iniciando.set(test.id);
    this.errorIniciar.set(null);

    this.realizaciones.iniciar(test.id).subscribe({
      next: (r) => {
        this.iniciando.set(null);
        this.router.navigate(['/realizaciones', r.id], { state: { realizacion: r } });
      },
      error: (err: HttpErrorResponse) => {
        this.iniciando.set(null);
        this.errorIniciar.set(
          err.status === 409
            ? 'Este test no está disponible o no tiene preguntas.'
            : 'No se ha podido iniciar el test. Inténtalo de nuevo.',
        );
      },
    });
  }

  protected pad(n: number): string {
    return String(n).padStart(2, '0');
  }
}
```

### `home-page.html` actualizado (sección «Elige un test» del `USER`)

```html
<section aria-labelledby="titulo-catalogo">
  <div class="inicio-encabezado">
    <div>
      <h2 id="titulo-catalogo">Elige un test</h2>
      <p>Empieza por el tema que quieras repasar.</p>
    </div>
    <span class="inicio-contador">{{ catalogo().length }} tests disponibles</span>
  </div>

  @if (errorIniciar()) {
    <div class="alert alert-danger" role="alert">{{ errorIniciar() }}</div>
  }

  @if (error()) {
    <div class="alert alert-danger" role="alert">No se han podido cargar los tests.</div>
  } @else if (!cargando() && catalogo().length === 0) {
    <p class="inicio-vacio">Todavía no hay tests publicados.</p>
  } @else {
    <div class="inicio-catalogo">
      @for (test of catalogo(); track test.id; let i = $index) {
        <article class="inicio-tarjeta">
          <div class="inicio-tarjeta-clasificacion">
            <span class="inicio-tarjeta-num">{{ pad(i + 1) }}</span>
            <span class="inicio-tarjeta-etiqueta">{{ test.etiquetas[0]?.nombre ?? '' }}</span>
          </div>
          <div>
            <h3>{{ test.nombre }}</h3>
            <p>{{ test.descripcion }}</p>
          </div>
          <div class="inicio-tarjeta-acceso">
            <hr />
            <div>
              <span>Test de práctica</span>
              <button
                type="button"
                class="btn"
                [class.btn-aula]="i === 0"
                [class.btn-aula-claro]="i !== 0"
                [disabled]="iniciando() !== null"
                (click)="empezar(test)"
              >
                {{ iniciando() === test.id ? 'Iniciando…' : 'Empezar →' }}
              </button>
            </div>
          </div>
        </article>
      }
    </div>
  }
  <p class="inicio-nota"><span aria-hidden="true">↻</span> Puedes volver a hacer cualquier test cuando quieras.</p>
</section>
```

### Checklist rápido para probar T-53
1. Entra como `USER` en la página de inicio (`/`).
2. Pulsa `Empezar →` en cualquier tarjeta de «Elige un test» y confirma que llama a `POST /api/tests/{id}/realizaciones` y te lleva directamente a `/realizaciones/:id`.
3. Ejecuta `npm test` en `/web` por si algún test antiguo de `home-page.spec.ts` esperaba el texto `'Ver tests'` o el enlace `/catalogo`.

---

## Usuario

No ha salido ningún error; continuamos con la **T-54**.