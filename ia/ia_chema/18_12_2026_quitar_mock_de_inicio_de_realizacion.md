# Web: quitar el mock de inicio de realización (T-44)

Conversaciones con Gemini y con Claude (18/12/2026, 11:42 – 12:34). Se incluyen los mensajes del usuario y las respuestas de los asistentes; se omiten salidas de herramientas, errores menores de 1–2 líneas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. Se conserva el diagnóstico real de errores que apareció durante la verificación en VS Code. Primero se recoge la conversación con Gemini y, a continuación, el contraste de la misma tarjeta con Claude, que añade la comprobación del contrato con la API (T-43) y el desajuste `opciones` / `respuestas`.

---

## Usuario

Antes de abordar la tarjeta T-45, se me ha reasignado con prioridad la tarjeta **[T-44] Web: quitar el mock de inicio de realización** (issue #83) desde Juan, ya que es necesaria para desbloquear al resto del equipo. Adjunto la captura de la tarjeta.

---

## Gemini

Prompt definitivo para la Tarjeta **[T-44] Web: quitar el mock de inicio de realización (issue #83)**:

> **Problema actual:** existe `USAR_MOCK_INICIAR = true` en `realizacion.service.ts`: al iniciar un test se muestran datos de ejemplo (`id: -1`) y finalizar no guarda nada, de modo que historial y estadísticas no reciben realizaciones reales desde la interfaz.
>
> **Criterios de aceptación:**
> 1. Eliminados `realizacion.mock.ts`, la constante `USAR_MOCK_INICIAR` y todos sus usos.
> 2. Flujo `catálogo → realizar → finalizar → resultado` probado contra la API real.
> 3. El resultado aparece en historial y estadísticas.

---

## Usuario

Adjunto `RealizacionController.java`, `realizacion.service.ts` y `realizacion.mock.ts` para aplicar la limpieza directamente y confirmar que las rutas coinciden con el backend.

---

## Gemini

En `RealizacionController.java` quedan confirmados los endpoints reales de `/api/realizaciones`:
- `GET /api/realizaciones` — Historial del usuario autenticado, paginado (`PagedModel<RealizacionResumenResponse>`) y ordenado por `fechaInicio DESC`.
- `GET /api/realizaciones/{id}` — Detalle del resultado de una realización propia ya finalizada (`ResultadoRealizacionResponse`).
- `PUT /api/realizaciones/{id}/finalizar` — Finaliza una realización con `FinalizarRealizacionRequest` y devuelve `ResultadoRealizacionResponse`.

### 1. `web/src/app/core/services/realizacion.service.ts` (versión limpia)

Se eliminan el import de `./realizacion.mock`, la constante `USAR_MOCK_INICIAR` y la comprobación `id === ID_REALIZACION_MOCK` (manteniendo intacto el TODO de `obtener(id)` que corresponde a la tarjeta T-47 de Marta):

```ts
import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Pagina } from '../shared/models/pagina.model';
import {
  FinalizarRealizacionRequest,
  RealizacionIniciada,
  RealizacionResumen,
  ResultadoRealizacion,
} from '../shared/models/realizacion.model';

@Service()
export class RealizacionService {
  private readonly http = inject(HttpClient);

  /** Crea una realización EN_CURSO o devuelve la que ya tenga el usuario (RN-10). 409 si el test está inactivo o vacío. */
  iniciar(testId: number): Observable<RealizacionIniciada> {
    return this.http.post<RealizacionIniciada>(`${environment.apiUrl}/tests/${testId}/realizaciones`, {});
  }

  /** TODO (T-26): este GET no existe aún en la API; solo se usa si se recarga sin el estado del router. */
  obtener(id: number): Observable<RealizacionIniciada> {
    return this.http.get<RealizacionIniciada>(`${environment.apiUrl}/realizaciones/${id}`);
  }

  finalizar(id: number, cuerpo: FinalizarRealizacionRequest): Observable<ResultadoRealizacion> {
    return this.http.put<ResultadoRealizacion>(
      `${environment.apiUrl}/realizaciones/${id}/finalizar`,
      cuerpo,
    );
  }

  /** Historial paginado del usuario (T-27). */
  historial(page: number, size: number): Observable<Pagina<RealizacionResumen>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Pagina<RealizacionResumen>>(`${environment.apiUrl}/realizaciones`, { params });
  }

  /** Detalle del resultado de una realización ya finalizada (T-27). */
  resultado(id: number): Observable<ResultadoRealizacion> {
    return this.http.get<ResultadoRealizacion>(`${environment.apiUrl}/realizaciones/${id}`);
  }
}
```

### 2. Archivos eliminados y comprobación
- Eliminar por completo `web/src/app/core/services/realizacion.mock.ts` (`ID_REALIZACION_MOCK`, `mockIniciar`, `mockFinalizar` y el array `PREGUNTAS`).
- Buscar en todo `/web` cualquier referencia restante a `USAR_MOCK_INICIAR`, `ID_REALIZACION_MOCK` o `realizacion.mock`.

---

## Usuario

Esto es lo que me aparece en la pestaña *Problems* de VS Code cuando lanzo `npm test`. ¿Qué está fallando?

---

## Gemini

Lo que ves en la pestaña *Problems* no viene de `npm test` (frontend Angular), sino de Java (`/api`):
- En `TestRealizacionController.java` (líneas 18, 20, 21 y 32), el compilador no encuentra `RealizacionService` ni `InicioRealizacion` (`cannot be resolved to a type`), normalmente por imports/caché desincronizada tras cambiar de rama o hacer merge.
- **Solución:** revisar los `import` de `TestRealizacionController.java` o ejecutar en VS Code `Java: Clean Java Language Server Workspace`. Para ver el resultado real de `npm test`, revisar la pestaña *Terminal*.
- El único aviso restante en `EstadisticaTest.java` (línea 3) es un *warning* por el import sin usar `org.assertj.core.api.Assertions.assertThat`, que no rompe compilación ni tests.

---

# Contraste con Claude

Se repite el análisis de la misma tarjeta con Claude, aportando el ZIP completo del repositorio y la captura de la tarjeta.

---

## Usuario

Soy Chema (tarjeta reasignada desde Juan) y debo completar con prioridad la tarjeta **[T-44] Web: quitar el mock de inicio de realización** (issue #83) en `/web`. Adjunto `Proyecto-Oposiciones.zip` y la captura de la tarjeta. Quiero localizar el mock y todos sus usos, comparar las llamadas HTTP de `realizacion.service.ts` con los endpoints y DTOs reales de `RealizacionController`, explicar cómo se manejan los errores sin volver a datos falsos y obtener una checklist de verificación manual del flujo catálogo → realizar → finalizar → resultado.

---

## Claude

El mock queda eliminado en `web`, pero **la tarjeta no se podía cerrar todavía**: el endpoint de inicio de realización no existía en la API. Los criterios 2 y 3 dependían de la T-43 de Marta.

### El bloqueo

Se buscó `POST /api/tests/{id}/realizaciones` en `origin/develop` y en la rama `t-24-iniciar-una-realización`, y no estaba en ninguna. `RealizacionController` solo tiene el historial, el detalle y `PUT .../finalizar`. La rama de la T-24 ya estaba dentro de `develop`, pero solo traía cambios de repositorio, sin el endpoint.

Quitar el mock sin esa API hace que «Iniciar» falle con un error (el catálogo lo muestra con `mensajeErrorHttp`, sin datos falsos). Se recomienda dejar la PR de la T-44 en *draft* y mergearla después de la T-43.

### Archivos

| Archivo | Acción |
|---|---|
| `web/src/app/services/realizacion.mock.ts` | **eliminado** |
| `web/src/app/services/realizacion.service.ts` | **modificado** |

La ruta real del servicio en el repositorio es `web/src/app/services/` (no `core/services/`). Era el único sitio con `USAR_MOCK_INICIAR`, y ningún spec ni componente importaba el mock. El `realizacion.service.ts` resultante coincide con la versión limpia de Gemini: sin el import del mock, sin la constante y sin la comprobación `id === ID_REALIZACION_MOCK`, y con el TODO de `obtener()` intacto por ser de la T-47.

### Qué cambia y cómo se manejan los errores

- **Antes:** `iniciar` devolvía un test fijo de «Constitución española» con `id: -1` y `finalizar` no guardaba nada.
- **Ahora:** `iniciar` devuelve lo que cree la API, con el `id` real de la base de datos, y `finalizar` hace el `PUT` real, que sí guarda. Por eso historial y estadísticas, que leen de la API, dejan de estar vacíos.
- **Errores sin volver a datos falsos:** al iniciar, `catalogo-tests-page` muestra el error con `mensajeErrorHttp` (un 409 si el test está inactivo o vacío); al finalizar, `realizar-test-page` hace `enviando.set(false)` y muestra `errorEnvio`, permitiendo reintentar; el interceptor de la T-12 se encarga del 401. No se añade ningún `catchError` que invente una respuesta.

### Contrato con el backend

| Llamada web | Backend | ¿Encaja? |
|---|---|---|
| `finalizar`: `PUT /realizaciones/{id}/finalizar` con `{respuestas:[{preguntaId, respuestaIds}]}` | `FinalizarRealizacionRequest` | Sí |
| `finalizar` → `ResultadoRealizacion` | `ResultadoRealizacionResponse` (`BigDecimal` → `number`, `Instant` → `string`) | Sí |
| `historial`: `GET /realizaciones` paginado | `PagedModel<RealizacionResumenResponse>` | Sí, igual que `Pagina<T>` |
| `resultado`: `GET /realizaciones/{id}` | `ResultadoRealizacionResponse` | Sí, solo para realizaciones finalizadas |
| `iniciar`: `POST /tests/{id}/realizaciones` | **no existía** | Pendiente de la T-43 |

### Verificación

No quedan referencias a `realizacion.mock`, `USAR_MOCK_INICIAR`, `ID_REALIZACION_MOCK`, `mockIniciar` ni `mockFinalizar` en `web/src`. El compilador de Angular (`ngc`) no da errores fuera de `estadisticas-page`, que falla por `chart.js` y `ng2-charts`, no instalados en el `node_modules` del ZIP (se arregla con `npm install`). No se pudo ejecutar `ng build`, `ng test` ni el flujo contra la API.

### Checklist manual

Con `npm install` hecho y la API arrancada con la T-43 integrada, entrando como `user` y con *Network* abierto:
1. **Catálogo → iniciar:** `POST .../api/tests/{id}/realizaciones` con 200/201, URL `/realizaciones/<id>` con id **positivo** (no `-1`), preguntas reales y ninguna opción con el campo `correcta`.
2. **Realizar:** responder algunas, dejar otra en blanco.
3. **Finalizar:** `PUT .../api/realizaciones/<id>/finalizar` con 200 y paso al resultado con puntuación y soluciones.
4. **Historial:** `/historial` debe listar la realización arriba, con fecha, estado «FINALIZADA» y la misma puntuación.
5. **Estadísticas:** `/estadisticas` debe incluirla.
6. **Errores:** desactivar un test como admin e iniciarlo con `user` (mensaje del 409); parar la API e iniciar un test (error, nunca el test de ejemplo).
7. **No recargar** la pantalla de realizar durante la prueba (depende de la T-47).

La PR se abre como `[T-44] Web: quitar el mock de inicio de realización` con `Closes #83`, como *draft* hasta que la T-43 esté en `develop`.

---

## Usuario

Vuelvo a revisar el proyecto (adjunto el ZIP actualizado) para ver si alguno de los cambios posteriores afecta a lo realizado antes.

---

## Claude

**La T-43 ya estaba en `develop`** (PR #92), así que el bloqueo desapareció, pero **el cambio anterior no bastaba**. Además, la rama de la T-44 de ese ZIP todavía tenía el mock (el cambio no se había aplicado).

### Desajuste de contrato: `opciones` frente a `respuestas`

La API real (`TestRealizacionController`, 201 si crea y 200 si la realización ya estaba en curso, `IniciarRealizacionResponse`) envía en cada pregunta el campo **`opciones`** y no envía `multiple`; el modelo web esperaba **`respuestas`**. Con solo quitar el mock, la pantalla de realizar se rompería al ordenar `p.respuestas` (`undefined`).

### Cambios necesarios para que el flujo funcione

Además de borrar `realizacion.mock.ts` y dejar `realizacion.service.ts` limpio:

- **`shared/models/realizacion.model.ts`:** en `PreguntaRealizacion`, `respuestas: OpcionRespuesta[]` pasa a `opciones: OpcionRespuesta[]`; se actualizan los comentarios del contrato (`IniciarRealizacionResponse`, 201 al crear y 200 si ya estaba en curso).
- **`pages/realizar-test-page/realizar-test-page.ts`:** tres cambios:
  ```ts
  .map((p) => ({ ...p, opciones: [...p.opciones].sort((a, b) => a.orden - b.orden) }));
  // ...
  for (const r of p.opciones) {
  // ...
  return p.opciones.filter((r) => marcadas[this.clavePregunta(r.id)]).map((r) => r.id);
  ```
- **`pages/realizar-test-page/realizar-test-page.html`:** los dos `@for (o of p.respuestas; ...)` pasan a `@for (o of p.opciones; ...)`.
- **No se toca** la clave `respuestas:` del cuerpo de `finalizar` (línea 130 del `.ts`): esa sí es correcta.

El compilador de Angular (`ngc`) no da errores fuera de `estadisticas-page`. No se pudo ejecutar `ng test` ni el flujo contra la API.

### Pendiente con Marta: `multiple`

La API no envía si una pregunta admite varias correctas, y la web, sin ese dato, la pinta como respuesta única (radio). Como la T-46 ya permite varias correctas, esas preguntas solo dejarían marcar una opción y se puntuarían mal. La solución es añadir un booleano `multiple` a `PreguntaRealizacion` en `RealizacionService.aRespuestaInicio`, con el número de correctas mayor que 1. Eso no revela cuáles son las correctas, así que respeta RN-11. Es código de la T-43, por lo que hay que coordinarlo con Marta o abrir una tarjeta aparte. La checklist manual sigue valiendo; en el paso 2 hay que tener en cuenta que una pregunta con varias correctas todavía saldrá con radios.
