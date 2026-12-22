# Modo práctica y simulacro en realizaciones (T-63)

**Fecha:** 22/12/2026  
**Tarea:** T-63 — Selección de modo (Práctica vs. Simulacro)

## Objetivo

Implementar la selección de modo en las realizaciones de tests, permitiendo al usuario elegir entre:
- **Práctica (`PRACTICA`):** sin límite de tiempo y con comprobación inmediata por pregunta.
- **Simulacro (`SIMULACRO`):** con límite de tiempo (`número de preguntas × 90 segundos`), cronómetro en pantalla y entrega automática al llegar a `00:00`.

Además, registrar y mostrar el modo y el tiempo utilizado en el historial y en el detalle del resultado.

---

## Cambios realizados

### 1. Backend (Spring Boot)
- **Modelo (`RealizacionTest`):**
  - Añadidos `modo` (`ModoRealizacion`: `PRACTICA` | `SIMULACRO`), `tiempoLimiteSegundos` y `tiempoUtilizadoSegundos`.
- **DTOs:**
  - Actualizados `IniciarRealizacionRequest`, `IniciarRealizacionResponse`, `RealizacionResumenResponse` y `ResultadoRealizacionResponse` para incluir los nuevos campos.
  - Añadidos `ComprobarPreguntaRequest` y `ComprobarPreguntaResponse`.
- **Servicio (`RealizacionService`):**
  - Cálculo de `tiempoLimiteSegundos` en modo `SIMULACRO` (`preguntas * 90s`).
  - Cálculo de `tiempoUtilizadoSegundos` al finalizar usando `Duration.between`.
  - Lógica de `comprobarPregunta` exclusiva para modo `PRACTICA`.
- **Controladores:**
  - `TestRealizacionController`: acepta `ModoRealizacion` en el `POST /api/tests/{id}/realizaciones` (por defecto `PRACTICA`).
  - `RealizacionController`: añadido el endpoint `POST /api/realizaciones/{id}/comprobar` para la comprobación inmediata por pregunta.

### 2. Frontend (Angular 22)
- **Modelos (`web/src/app/shared/models/realizacion.model.ts`):**
  - Añadido tipo `ModoRealizacion`, campos nuevos en DTOs e interfaces `ComprobarPreguntaRequest` / `ComprobarPreguntaResponse`.
- **Servicio (`web/src/app/services/realizacion.service.ts`):**
  - `iniciar(testId, modo = 'PRACTICA')` envía `{ modo }` en el body.
  - Añadido `comprobarPregunta(realizacionId, body)`.
  - Ajustadas las rutas para coincidir con el backend:
    - `obtenerEnCurso(id)` → `GET /api/realizaciones/{id}/en-curso`
    - `detalle(id)` → `GET /api/realizaciones/{id}`
- **Inicio y catálogo (`home-page.html`, `catalogo-tests-page`):**
  - Añadido selector de modo (`Práctica` / `Simulacro`) en cada tarjeta de test antes de pulsar **Empezar →**.
- **Realización del test (`realizar-test-page.ts/.html`):**
  - Cronómetro con entrega automática al llegar a `00:00` en modo `SIMULACRO` (calculado desde `fechaInicio` + `tiempoLimiteSegundos`).
  - Botón **Comprobar** en modo `PRACTICA` con feedback visual (verde/rojo) y bloqueo de edición de la pregunta ya comprobada.
  - Badge de modo en la cabecera.
- **Historial y resultado (`historial-page.ts/.html`, `resultado-page.ts/.html`):**
  - Añadidas columnas/badges de **Modo** y **Tiempo** con el helper `formatearTiempo(segundos)`.

---

## Incidencias resueltas durante la integración y pruebas

1. **Firma de `iniciar()` en `home-page.ts`:**
   - Error `Expected 1 arguments, but got 2`.
   - Solución: actualizar `realizacion.service.ts` para aceptar `modo: ModoRealizacion = 'PRACTICA'`.

2. **Inconsistencia en nombres de métodos de `RealizacionService`:**
   - `realizar-test-page.ts` llamaba a `obtener(...)` → cambiado a `obtenerEnCurso(...)`.
   - `resultado-page.ts` llamaba a `resultado(...)` → cambiado a `detalle(...)`.

3. **Error `No static resource api/realizaciones/{id}/resultado` al empezar:**
   - El frontend apuntaba a `/{id}/resultado` y `/{id}` cuando en `RealizacionController` las rutas reales son:
     - `GET /api/realizaciones/{id}/en-curso` (en curso)
     - `GET /api/realizaciones/{id}` (detalle/resultado)
   - Solución: corregir ambas URLs en `realizacion.service.ts` y añadir `POST /api/realizaciones/{id}/comprobar` en `RealizacionController`.

4. **Ejecución de tests en Windows (`./mvnw test`):**
   - Error `CreateProcess error=2` porque en Windows se usa `.\mvnw.cmd test` (o el panel lateral **Maven → Lifecycle → test** en IntelliJ).

5. **Fallos en `TestControllerTest` (127/132 en verde):**
   - Un test previo sin `@Transactional` dejaba el registro `"Test T-51"` en `REALIZACIONES_TEST`, provocando conteos inesperados y errores de FK al hacer `deleteAll()`.
   - Solución: limpiar `realizacionTestRepository.deleteAll()` antes de `testRepository.deleteAll()` en el `@BeforeEach` de `TestControllerTest` (o añadir `@Transactional` al test que crea `"Test T-51"`).

---

## Verificación
- Backend: tests ejecutados desde IntelliJ (`Maven → proyecto-oposiciones-api → Lifecycle → test`).
- Frontend: flujo completo probado de extremo a extremo (selección de modo, `PRACTICA` con comprobación inmediata, `SIMULACRO` con cronómetro, entrega, historial y resultado).