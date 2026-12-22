# Error de compilación y restauración de T-62 y T-64

Conversación con Claude Code (21/12/2026). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

## Usuario

que falla? cannot find symbol

## Claude

Voy a compilar la API para ver el error exacto.

`opcionesDe` tampoco está definido en ningún sitio. Veo cómo se cargan las respuestas en el resto del servicio.

Fallaba [RealizacionService.java:310](api/src/main/java/com/example/proyecto_oposiciones_api/realizacion/service/RealizacionService.java:310), en `corregirRepaso`. Llamaba a `opcionesDe(delRepaso)`, y no existen ni ese método ni esa variable. Parece un resto del merge de la rama del modo simulacro con `develop`.

Lo cambié por el mismo patrón que usa el resto del servicio. Carga las respuestas de las preguntas falladas con `respuestaRepository.findByPreguntaIds(falladas.keySet())` y las agrupa por pregunta.

`mvnw compile` ahora termina sin errores. No he ejecutado los tests ni he hecho commit.

## Usuario

haz commit de esto

## Claude

Hecho: commit `692084b` en `develop` con el arreglo de `RealizacionService.java` (sin líneas de coautor). El árbol de trabajo está limpio. No he hecho push.

## Usuario

haz push

## Claude

El push a `develop` lo rechazó GitHub: la rama está protegida y exige que los cambios entren por pull request.

Para subirlo habría que crear una rama nueva desde `develop` (por ejemplo `fix/corregir-repaso-compilacion`), hacer push de esa rama y abrir un PR hacia `develop`. Todavía no he hecho nada de eso.

¿Creo la rama, hago push y abro el PR hacia `develop`?

## Usuario

sí, crea la rama y abre el PR

## Claude

Falló la conexión con GitHub. Reintento una vez.

Abrí el PR [ruizcajua25/Proyecto-Oposiciones#149](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/149) desde `fix/corregir-repaso-compilacion` hacia `develop`.

El primer intento falló por un corte de conexión con GitHub. El segundo funcionó.

El PR está abierto y necesita una revisión antes de poder fusionarse. No hay checks de CI configurados y no lo he fusionado. Ahora estás en la rama del fix, no en `develop`.

## Usuario

/run

## Claude

La API ya responde (401), así que solo arranco la web.

El código tiene buena pinta a simple vista. Compilo la web para ver el error real.

`id` ahora puede ser `undefined` (repaso global, T-64), pero el servicio exige `number`. Miro cómo está el servicio y si la API tiene endpoints globales.

El merge parece haber perdido la parte global de T-64 en el servicio y la API. Compruebo qué añadió ese commit.

Es el mismo error que ya había localizado. Restauro las piezas de T-64 que perdió el merge, empezando por ver qué añadió ese commit en la API.

Confirmado: el merge pisó el servicio de la API con la versión anterior a T-64. Veo el estado actual de cada pieza para reaplicarlo sobre lo nuevo del simulacro.

Ahora el controlador y el servicio web.

Compruebo que el resto de T-64 (modelo, rutas, historial, test) sigue presente, y compilo ambas partes.

Ambas partes compilan sin errores (el aviso del bucle de espera de la web es del `ng serve` que ya se había parado). Ejecuto los tests de realización, incluido `RepasoGlobalTest`.

El error de `repasoPage` ya está arreglado, y la causa era más grande de lo que parecía. Al fusionar el modo simulacro con `develop`, el merge pisó parte de T-64 (el repaso global de falladas y en blanco). `repaso-page.ts` conservaba el `id` opcional, pero el servicio web exigía `number`. La API había perdido los endpoints globales y su servicio, y de ahí venía también el error de `delRepaso` del principio.

Qué he restaurado:
- **Servicio web** ([realizacion.service.ts](web/src/app/services/realizacion.service.ts)): `obtenerRepaso` y `corregirRepaso` aceptan `id` opcional. Sin `id` usan `/realizaciones/repaso`.
- **API, controlador**: vuelven `GET /repaso` y `POST /repaso/corregir`.
- **API, servicio**: vuelven `obtenerRepasoGlobal` y `corregirRepasoGlobal`. El repaso por realización y el global comparten ahora la lógica de corrección. Mi arreglo anterior de `opcionesDe` queda integrado en ese código.

Comprobaciones: `tsc` de la web no da errores, la API compila y pasan los 26 tests de realización (incluidos los 4 de `RepasoGlobalTest`). No he vuelto a arrancar `ng serve`, así que no he probado la pantalla en el navegador.

Los cambios no están commiteados. Estás en la rama `fix/corregir-repaso-compilacion`, la del PR 149.

## Usuario

haz un testeo completo de la aplicacion y dame una lista de los fallos que encuentres

## Claude

La API pasa los 136 tests. El build de la web falló por red (no llega a Google Fonts), no por el código. Pruebo con la configuración de desarrollo y lanzo los tests de la web.

4 tests de la web fallan, todos en `realizar-test-page.spec.ts`. Veo por qué.

El método `limpiarRespuesta` existe en el `.ts`, pero el botón no está en la plantilla. Otra pérdida del merge (T-62). Lo confirmo.

Confirmado: el botón "Limpiar respuesta" (T-62) también se perdió en la plantilla. Sigo con la prueba en el navegador y busco restos de merge.

La web ya responde, pero la API ya no está arriba. La arranco.

La API terminó con error. Miro el log.

Encontré un fallo real, de código, y dos limitaciones del entorno. No pude hacer la prueba manual en el navegador.

## Fallo de código

**1. Falta el botón "Limpiar respuesta" (T-62).**
- El merge del modo simulacro lo quitó de [realizar-test-page.html](web/src/app/pages/realizar-test-page/realizar-test-page.html). El método `limpiarRespuesta` sigue en el `.ts`, pero ningún elemento lo llama. El botón original estaba justo antes de "Anterior / Siguiente" y se desactivaba si la pregunta no tenía respuesta.
- Por eso fallan 4 tests de la web, todos en `realizar-test-page.spec.ts`, con `Cannot read properties of undefined (reading 'click')`.
- Los otros 65 tests de la web pasan.

## Limitaciones del entorno

**2. `ng build` de producción falla sin internet.** El error es `Inlining of fonts failed` al descargar Source Sans 3 de Google Fonts, con `ETIMEDOUT`. Con `--configuration development` compila bien. El código no es la causa, pero el build de producción depende de que haya red.

**3. La API no arranca desde esta sesión.** El error es `Unable to establish loopback connection` de Java al levantar Tomcat. Es un problema del entorno y no del código, porque `mvnw test` sí funciona.

## Lo que pasa

- **API:** 136 tests, 0 fallos.
- **Web:** `tsc` limpio, build de desarrollo correcto y 65 de 69 tests pasan.
- **Restos de merge:** no hay marcadores de conflicto en el repo.

## Sin probar

No pude recorrer la app en el navegador, así que no he probado el flujo del modo práctica y simulacro (cronómetro y feedback inmediato), el repaso global ni el historial. Eso conviene que lo pruebes tú con `/run` en tu máquina.

Los dos merges que han perdido código en esta sesión (T-62 y T-64) sugieren revisar si se perdió algo más. Las piezas que ya sé que se restauraron o faltan son las de repaso global y el botón de limpiar.

## Usuario

Sí, restaurar

## Claude

Tras comprobar una pregunta en modo práctica sus controles se bloquean, así que desactivo también el botón en ese caso para no vaciar una respuesta ya corregida.

Restaurado el botón "Limpiar respuesta" en [realizar-test-page.html](web/src/app/pages/realizar-test-page/realizar-test-page.html), justo antes de "Anterior / Siguiente". Ya pasan los 69 tests de la web (antes fallaban 4) y `tsc` no da errores.

Respecto al original, añadí una condición: el botón también se desactiva cuando la pregunta ya está comprobada en modo práctica. Esas preguntas quedan bloqueadas y vaciarlas daría un estado incoherente.

Siguen sin commit estos cambios y los de T-64. Están en la rama `fix/corregir-repaso-compilacion`, la del PR 149.

## Usuario

levanta el proyecto y haz un testeo de toda la aplicacion

## Claude

Ninguno de los dos está levantado. Arranco la API y la web.

Paré aquí. Esto es lo que quedó:

- **API:** el arranque terminó con error (código 1). No miré el log esta vez. Antes falló por `Unable to establish loopback connection`, un problema del entorno de Java en esta sesión, y probablemente es lo mismo.
- **Web:** `ng serve` lo lancé yo (tarea `b7f3io4yf`) y puede seguir en marcha. No comprobé si responde.
- **Código:** los cambios sin commit (T-64 y el botón "Limpiar respuesta") siguen en `fix/corregir-repaso-compilacion`. El PR 149 ya está fusionado, así que antes de hacer commit habría que crear una rama nueva desde `develop` actualizado.

¿Quieres que retome el arranque y el testeo completo? Empezaría por leer el log de la API para confirmar la causa, y si es el loopback, te diría cómo levantarla desde tu terminal.

## Usuario

no haz commit, push y pr

## Claude

Los cambios pasaron limpios a la rama nueva. Commit, push y PR.

Hecho: PR [ruizcajua25/Proyecto-Oposiciones#150](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/150) abierto hacia `develop`.

- **Rama:** `fix/restaurar-repaso-global-y-limpiar`, creada desde `develop` actualizado, porque el PR 149 ya estaba fusionado. Sin force-push.
- **Contenido:** el repaso global (T-64) en la API y la web, y el botón "Limpiar respuesta" (T-62).
- **Estado:** pendiente de revisión, sin checks de CI.

El `ng serve` que lancé antes puede seguir en marcha (tarea `b7f3io4yf`). La API sigue sin arrancar desde esta sesión, así que el testeo completo con la app levantada sigue pendiente. ¿Quieres que lo retome?
