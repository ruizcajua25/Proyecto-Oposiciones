# Web: gestión de preguntas (T-22)

Conversación con Gemini (17/12/2026, 11:58 – 12:03). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales.

---

## Usuario

Ahora corresponde abordar la tarjeta **[T-22] Web: gestión de preguntas** (issue #27). Necesito un prompt refinado para su realización, siguiendo la misma estructura que los anteriores, y adjunto `Proyecto-Oposiciones.zip` y la captura de la tarjeta.

**Requisitos y criterios de aceptación de la tarjeta:**
- **Listado paginado:** Página de gestión de preguntas con tabla/listado paginado consumiendo `GET /api/preguntas?page=...&size=...`.
- **Formulario con `FormArray`:** Formulario reactivo (`Reactive Forms`) para crear y editar preguntas con respuestas dinámicas (añadir nueva respuesta, quitar respuesta, marcar si es correcta y gestionar su orden).
- **Validación en el cliente:** Mínimo 2 respuestas y al menos 1 respuesta correcta.
- **Integración real contra la API y manejo de errores:** Alta (`POST`), edición (`PUT`) y borrado (`DELETE`) funcionando contra `/api/preguntas` y mostrando de forma clara los errores devueltos por el backend (en especial `400`, `404` y `409 Conflict` cuando una pregunta está asociada a un test o una respuesta tiene realizaciones registradas).

---

## Gemini

Prompt definitivo para la Tarjeta **[T-22] Web: gestión de preguntas (issue #27)**:

> **Rol y Contexto:**
> Actúa como un desarrollador Senior de Angular y mentor técnico. Te adjunto `Proyecto-Oposiciones.zip` (estado actual en `/web` con Angular moderno *standalone* y estructura `core/services/`, `core/guards/`, `core/interceptors/`, `pages/`, `components/`, `shared/`, normas del equipo y backend en `/api` con el CRUD de preguntas de T-21 devolviendo `ProblemDetail` RFC 7807) y `pmdm26.zip` como referencia estricta de nivel técnico y estilo de código.
>
> **Mi Tarea:**
> Completar la Tarjeta `[T-22] Web: gestión de preguntas` (issue #27) en `/web` cumpliendo los criterios de listado paginado, formulario reactivo con `FormArray`, validación en cliente (mínimo 2 respuestas y al menos 1 correcta) e integración real contra `/api/preguntas` con manejo de errores `400`, `404` y `409 Conflict`.
>
> **Instrucciones de Ejecución Obligatorias:**
> 1. **Diagnóstico previo:** Inspeccionar los DTOs reales del backend (`PreguntaRequest`, `PreguntaResponse`, `RespuestaRequest`, `RespuestaResponse`), páginas CRUD existentes, `app.routes.ts`, el menú por rol (T-12) y el interceptor JWT.
> 2. **Nivel estricto del temario:** Componentes *standalone*, `ReactiveFormsModule`, `FormBuilder`, `FormArray`, `FormGroup`, `Validators`, validadores personalizados, `inject(...)`, `@if` / `@for`, `HttpClient`. Sin librerías externas innecesarias.
> 3. **Razonamiento paso a paso:** Explicar cómo se tipa `Page<T>`, cómo se construye y valida el `FormArray`, cómo se precargan los `id` en modo edición, cómo se extrae el mensaje de `ProblemDetail` (`error.error?.detail`) y cómo se maneja la paginación y el borrado con confirmación.
> 4. **Entrega completa:** Modelos TypeScript, servicio HTTP, componente(s) (`.ts`, `.html`, `.css`), registro de rutas protegidas para `ADMIN` y checklist de verificación manual.

---

## Usuario

Empecemos a implementar la tarjeta **T-22** aquí mismo. Explícame paso a paso cómo se hace y el porqué de cada decisión técnica.

---

## Gemini

Vamos a implementar la Tarjeta **[T-22] Web: gestión de preguntas (issue #27)** paso a paso, respetando los DTOs reales del backend (T-21) y la estructura `core/shared/pages/components` del proyecto Angular (`environment.apiUrl`, `authGuard`, interceptor JWT, componentes *standalone*, `@if` / `@for`, `ReactiveFormsModule` y respuestas `ProblemDetail` RFC 7807).

### Paso 1: Modelos TypeScript (`web/src/app/core/models/pregunta.model.ts`)

**Por qué lo hacemos así:** clavamos las interfaces exactamente a los `record` de Java del backend (`PreguntaResponse`, `PreguntaRequest`, `RespuestaResponse`, `RespuestaRequest`) y tipamos `PageResponse<T>` para la paginación estándar de Spring Data (`content`, `totalElements`, `totalPages`, `number`, `size`).

```ts
export interface RespuestaResponse {
  id: number;
  texto: string;
  correcta: boolean;
  orden: number;
}

export interface PreguntaResponse {
  id: number;
  enunciado: string;
  fechaCreacion: string;
  respuestas: RespuestaResponse[];
}

export interface RespuestaRequest {
  id: number | null;
  texto: string;
  correcta: boolean;
  orden: number;
}

export interface PreguntaRequest {
  enunciado: string;
  respuestas: RespuestaRequest[];
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number; // página actual (empieza en 0)
  size: number;
  first: boolean;
  last: boolean;
}
```

### Paso 2: Servicio HTTP (`web/src/app/core/services/pregunta.service.ts`)

**Por qué lo hacemos así:**
- Usamos `inject(HttpClient)` (sintaxis moderna de Angular).
- Centralizamos todas las llamadas a `${environment.apiUrl}/preguntas` en un único servicio `providedIn: 'root'`.
- El interceptor JWT de la T-12 añade automáticamente la cabecera `Authorization: Bearer <token>`.
- Pasamos `page` y `size` con `HttpParams` para la paginación de Spring Boot.

```ts
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  PageResponse,
  PreguntaRequest,
  PreguntaResponse,
} from '../models/pregunta.model';

@Injectable({
  providedIn: 'root',
})
export class PreguntaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/preguntas`;

  listar(page = 0, size = 10): Observable<PageResponse<PreguntaResponse>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<PageResponse<PreguntaResponse>>(this.baseUrl, { params });
  }

  obtenerPorId(id: number): Observable<PreguntaResponse> {
    return this.http.get<PreguntaResponse>(`${this.baseUrl}/${id}`);
  }

  crear(payload: PreguntaRequest): Observable<PreguntaResponse> {
    return this.http.post<PreguntaResponse>(this.baseUrl, payload);
  }

  actualizar(id: number, payload: PreguntaRequest): Observable<PreguntaResponse> {
    return this.http.put<PreguntaResponse>(`${this.baseUrl}/${id}`, payload);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
```

### Paso 3: Página de gestión con listado paginado y formulario `FormArray`

**Decisiones técnicas clave:**
- **Validador personalizado (`respuestasValidator`):** aplicado directamente al `FormArray`, comprueba `minRespuestas` (mínimo 2) y `minCorrectas` (al menos 1 marcada como `correcta: true`).
- **Conservar el `id` en modo edición:** cada `FormGroup` dentro del `FormArray` guarda un control `id` (`null` si es nueva, o su `id` real si viene del backend) para que el backend sepa si actualizar o crear y pueda lanzar `409 Conflict` si se intenta borrar una respuesta con realizaciones.
- **Gestión de errores `ProblemDetail`:** extraemos `err?.error?.detail ?? err?.error?.title ?? 'Ha ocurrido un error al comunicarse con el servidor.'`.

#### 3.1. `web/src/app/pages/preguntas-page/preguntas-page.component.ts`

```ts
import { Component, OnInit, inject } from '@angular/core';
import {
  AbstractControl,
  FormArray,
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { CommonModule } from '@angular/common';
import { PreguntaService } from '../../core/services/pregunta.service';
import {
  PreguntaRequest,
  PreguntaResponse,
  RespuestaResponse,
} from '../../core/models/pregunta.model';

function respuestasValidator(control: AbstractControl): ValidationErrors | null {
  const formArray = control as FormArray;
  const errores: ValidationErrors = {};

  if (formArray.length < 2) {
    errores['minRespuestas'] = true;
  }

  const hayCorrecta = formArray.controls.some(
    (grupo) => grupo.get('correcta')?.value === true
  );
  if (!hayCorrecta) {
    errores['minCorrectas'] = true;
  }

  return Object.keys(errores).length > 0 ? errores : null;
}

@Component({
  selector: 'app-preguntas-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './preguntas-page.component.html',
  styleUrl: './preguntas-page.component.css',
})
export class PreguntasPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly preguntaService = inject(PreguntaService);

  preguntas: PreguntaResponse[] = [];
  paginaActual = 0;
  readonly tamanioPagina = 10;
  totalPaginas = 0;
  totalElementos = 0;

  cargando = false;
  guardando = false;
  editandoId: number | null = null;
  mensajeError: string | null = null;
  mensajeExito: string | null = null;

  readonly form: FormGroup = this.fb.group({
    enunciado: ['', [Validators.required, Validators.maxLength(1000)]],
    respuestas: this.fb.array([], [respuestasValidator]),
  });

  ngOnInit(): void {
    this.inicializarRespuestasPorDefecto();
    this.cargarPreguntas();
  }

  get respuestas(): FormArray {
    return this.form.get('respuestas') as FormArray;
  }

  private crearGrupoRespuesta(respuesta?: RespuestaResponse): FormGroup {
    return this.fb.group({
      id: [respuesta?.id ?? null],
      texto: [respuesta?.texto ?? '', [Validators.required, Validators.maxLength(500)]],
      correcta: [respuesta?.correcta ?? false],
    });
  }

  private inicializarRespuestasPorDefecto(): void {
    this.respuestas.clear();
    this.respuestas.push(this.crearGrupoRespuesta());
    this.respuestas.push(this.crearGrupoRespuesta());
  }

  agregarRespuesta(): void {
    this.respuestas.push(this.crearGrupoRespuesta());
    this.respuestas.markAsTouched();
  }

  quitarRespuesta(index: number): void {
    if (this.respuestas.length <= 2) {
      this.mensajeError = 'Una pregunta debe tener al menos 2 respuestas.';
      return;
    }
    this.respuestas.removeAt(index);
    this.respuestas.markAsTouched();
  }

  cargarPreguntas(pagina = this.paginaActual): void {
    this.cargando = true;
    this.mensajeError = null;

    this.preguntaService.listar(pagina, this.tamanioPagina).subscribe({
      next: (page) => {
        this.preguntas = page.content;
        this.paginaActual = page.number;
        this.totalPaginas = page.totalPages;
        this.totalElementos = page.totalElements;
        this.cargando = false;
      },
      error: (err) => {
        this.mensajeError = this.extraerMensajeError(err);
        this.cargando = false;
      },
    });
  }

  guardar(): void {
    this.mensajeError = null;
    this.mensajeExito = null;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: PreguntaRequest = {
      enunciado: this.form.value.enunciado.trim(),
      respuestas: this.respuestas.controls.map((grupo, index) => ({
        id: grupo.get('id')?.value ?? null,
        texto: (grupo.get('texto')?.value ?? '').trim(),
        correcta: Boolean(grupo.get('correcta')?.value),
        orden: index + 1,
      })),
    };

    this.guardando = true;

    const peticion$ =
      this.editandoId !== null
        ? this.preguntaService.actualizar(this.editandoId, payload)
        : this.preguntaService.crear(payload);

    peticion$.subscribe({
      next: () => {
        this.mensajeExito =
          this.editandoId !== null
            ? 'Pregunta actualizada correctamente.'
            : 'Pregunta creada correctamente.';
        this.cancelarEdicion();
        this.cargarPreguntas(this.paginaActual);
        this.guardando = false;
      },
      error: (err) => {
        this.mensajeError = this.extraerMensajeError(err);
        this.guardando = false;
      },
    });
  }

  editar(pregunta: PreguntaResponse): void {
    this.mensajeError = null;
    this.mensajeExito = null;
    this.editandoId = pregunta.id;

    this.form.patchValue({ enunciado: pregunta.enunciado });

    this.respuestas.clear();
    const ordenadas = [...pregunta.respuestas].sort((a, b) => a.orden - b.orden);
    ordenadas.forEach((resp) => this.respuestas.push(this.crearGrupoRespuesta(resp)));

    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cancelarEdicion(): void {
    this.editandoId = null;
    this.form.reset();
    this.inicializarRespuestasPorDefecto();
  }

  eliminar(pregunta: PreguntaResponse): void {
    this.mensajeError = null;
    this.mensajeExito = null;

    const confirmar = window.confirm(
      `¿Seguro que deseas eliminar la pregunta #${pregunta.id}?`
    );
    if (!confirmar) return;

    this.preguntaService.eliminar(pregunta.id).subscribe({
      next: () => {
        this.mensajeExito = 'Pregunta eliminada correctamente.';
        if (this.editandoId === pregunta.id) {
          this.cancelarEdicion();
        }
        const nuevaPagina =
          this.preguntas.length === 1 && this.paginaActual > 0
            ? this.paginaActual - 1
            : this.paginaActual;
        this.cargarPreguntas(nuevaPagina);
      },
      error: (err) => {
        this.mensajeError = this.extraerMensajeError(err);
      },
    });
  }

  paginaAnterior(): void {
    if (this.paginaActual > 0) {
      this.cargarPreguntas(this.paginaActual - 1);
    }
  }

  paginaSiguiente(): void {
    if (this.paginaActual < this.totalPaginas - 1) {
      this.cargarPreguntas(this.paginaActual + 1);
    }
  }

  private extraerMensajeError(err: any): string {
    if (err?.error?.detail) return err.error.detail;
    if (err?.error?.title) return err.error.title;
    if (typeof err?.error === 'string') return err.error;
    return 'Ha ocurrido un error al comunicarse con el servidor.';
  }
}
```

### Paso 4: Ruta protegida en `app.routes.ts` y enlace en el menú

```ts
{
  path: 'preguntas',
  loadComponent: () =>
    import('./pages/preguntas-page/preguntas-page.component').then(
      (m) => m.PreguntasPageComponent
    ),
  canActivate: [authGuard],
  data: { roles: ['ADMIN'] },
},
```

### Paso 5: Checklist de verificación rápida
1. **Validación del `FormArray`:** intentar enviar sin ninguna respuesta correcta → debe mostrarse «Debe haber al menos 1 respuesta marcada como correcta».
2. **Alta:** crear una pregunta con 3 respuestas (una correcta) → debe aparecer en el listado.
3. **Edición:** modificar enunciado y texto de una respuesta existente (conservando su `id`) y guardar → debe actualizarse sin duplicar respuestas.
4. **Borrado y error 409:** borrar una pregunta libre (se elimina) e intentar borrar una asociada a un test → debe mostrarse el mensaje devuelto por `ProblemDetail`.