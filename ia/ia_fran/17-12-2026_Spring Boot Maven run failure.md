# Spring Boot Maven run failure

Conversación con Claude Code (17/12/2026). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales. Las respuestas de Claude se reproducen tal cual.

## Usuario

¿Por qué falla el arranque de la API con `mvnw.cmd spring-boot:run`?

> Se adjunta la salida de `mvnw.cmd spring-boot:run` (omitida aquí por su extensión).

## Claude

Voy a corregir el método para que apunte a la propiedad real y actualizar sus usos.

## Claude

Falla el arranque de la API por un nombre de propiedad que no existe en una consulta derivada de Spring Data. No he ejecutado la aplicación después del cambio, así que no está verificado.

**Causa:** `RespuestaRealizacionRepository` declaraba `existsByRespuestaId(Long)`. Spring Data convierte ese nombre en una consulta sobre una propiedad `respuestaId`, y la entidad `RespuestaRealizacion` no la tiene. Lo que tiene es `Set<Respuesta> respuestasSeleccionadas`. Por eso el bean del repositorio no se puede crear. De ahí cae en cadena `PreguntaService`, luego `PreguntaController` y todo el contexto.

**Arreglo:** he renombrado el método a `existsByRespuestasSeleccionadasId`, que navega por `respuestasSeleccionadas.id`. Lo he actualizado en tres sitios:
- [RespuestaRealizacionRepository.java](api/src/main/java/com/example/proyecto_oposiciones_api/realizacion/repository/RespuestaRealizacionRepository.java)
- [PreguntaService.java:87](api/src/main/java/com/example/proyecto_oposiciones_api/pregunta/service/PreguntaService.java:87)
- [PreguntaControllerTest.java:117](api/src/test/java/com/example/proyecto_oposiciones_api/pregunta/PreguntaControllerTest.java:117)

Vuelve a lanzar `mvnw.cmd spring-boot:run`. Si aparece otro error, pásamelo.

