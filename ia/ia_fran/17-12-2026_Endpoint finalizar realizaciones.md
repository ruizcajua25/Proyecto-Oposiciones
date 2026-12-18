# Endpoint finalizar realizaciones

Conversación con Claude Code (17/12/2026). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales. Las respuestas de Claude se reproducen tal cual.

## Usuario

Corresponde abordar la siguiente tarea. Crea una rama nueva siguiendo el estándar de nomenclatura del proyecto.

> **Descripción.** `PUT /api/realizaciones/{id}/finalizar` recibe las respuestas seleccionadas, calcula la puntuación por pregunta y total, fija el estado `FINALIZADA` y devuelve el resultado.
>
> **Criterios de aceptación**
> - Regla de corrección de `ENTIDADES.md` (RN-09) implementada y probada con casos de respuesta única y múltiple.
> - Las preguntas sin responder puntúan 0 y se registran igualmente.
> - Solo el dueño de la realización puede finalizarla; una realización `FINALIZADA` no se puede reenviar (409).
> - Las puntuaciones obtenidas quedan guardadas.

## Claude

Estoy revisando cómo obtienen el usuario autenticado los controladores y cómo son los tests existentes, para seguir el mismo estilo.

## Claude

Ahora escribo DTOs, servicio y controlador.

## Claude

Ya está hecho el endpoint `PUT /api/realizaciones/{id}/finalizar` (T-25) en la rama `feature/T-25-enviar-respuestas-y-calcular-resultado`, creada desde `develop` según `Intrucciones_equipo.md`. El proyecto completo pasa 78 tests, 11 de ellos nuevos. No he hecho commit ni push.

- **Corrección (RN-09):** una pregunta puntúa su `TestPregunta.puntuacion` solo si las respuestas marcadas coinciden exactamente con las correctas. Si falta alguna, sobra alguna o la pregunta está en blanco, puntúa 0.
- **Sin responder:** se crea una `RespuestaRealizacion` por cada pregunta del test, también las no respondidas, con puntuación 0.
- **Guardado:** se guardan la puntuación de cada pregunta, la total, la máxima, `fechaFin` y el estado `FINALIZADA`.
- **Respuesta:** devuelve el resultado con las respuestas marcadas y las correctas de cada pregunta.
- **Dueño y 409:** el dueño lo toma del token (`Authentication.getName()`). Reenviar una realización ya `FINALIZADA` devuelve 409.
- **Validación:** si se envía una pregunta que no es del test, una respuesta que no es de esa pregunta o una pregunta repetida, devuelve 422.

Hay dos cosas que debes tener en cuenta:
- **No dueño:** devuelvo 404 y no 403, para no revelar que la realización existe (RN-14). Si prefieres 403, es un cambio pequeño.
- **Iniciar realización:** el endpoint de T-24 no está en `develop`, así que no se puede crear una realización desde la API todavía. Mis tests crean la realización directamente en la base de datos.

Los tests nuevos están en `api/src/test/java/com/example/proyecto_oposiciones_api/realizacion/FinalizarRealizacionTest.java`. Cubren respuesta única y múltiple (exacta, parcial y con una respuesta de más), preguntas sin responder, guardado, 409, 404, 422 y 401.

Me falta commitear y abrir la PR. El mensaje de commit sería `feat(api): añadir endpoint para finalizar realización y calcular resultado (T-25)`. También falta marcar los criterios de T-25 en `Kanban.md`.

## Usuario

Realiza el commit y abre la Pull Request.

## Claude

`ls-remote` funciona ahora, así que el fallo era intermitente. Reintento el push.

## Claude

El push ya funciona (el fallo era una conexión intermitente). Creo la PR.

## Claude

He commiteado el cambio y abierto la [PR #71](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/71) contra `develop`.

- **Commit:** `be2171c`, con el mensaje `feat(api): añadir endpoint para finalizar realización y calcular resultado (T-25)`.
- **PR:** se titula `[T-25] API: enviar respuestas y calcular resultado` e incluye `Closes #30`, el issue de T-25.
- **Estado:** no tiene checks de CI y está bloqueada hasta tener las 2 aprobaciones que exigen las normas del equipo. GitHub la marca como fusionable, sin conflictos.

El primer `git push` falló dos veces por conexión intermitente con github.com, y al tercer intento funcionó.

Falta marcar los criterios de T-25 en `Kanban.md` y mover la tarjeta a `En revisión`, como dice `Intrucciones_equipo.md`. No lo he tocado.

## Usuario

Actualiza el tablero Kanban y mueve la tarjeta a «En revisión».

## Claude

`Kanban.md` ya tiene T-25 en `En revisión`, con sus 4 criterios de aceptación marcados. El cambio está en el commit `309d19a`, subido a la [PR #71](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/71).

- **Mensaje del commit:** `docs(docs): mover T-25 a En revisión y marcar criterios (T-25)`. Usé el ámbito `docs`, que existe en la guía de commits, aunque queda repetido.
- **Tablero de GitHub:** no lo he movido. La issue #30 no está en ningún GitHub Project (`projectItems` sale vacío), así que ahí tendrás que moverla a mano.
- **Resto del tablero:** el `Kanban.md` seguía con todas las tarjetas en `Por hacer`, incluidas las que ya están hechas, como T-24. Solo he tocado T-25.
- **Límite de revisión:** con T-25 hay 1 tarjeta en `En revisión`, dentro del máximo de 2.

