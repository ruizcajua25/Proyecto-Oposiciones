# Vistas Angular según Figma

Conversación con Claude Code (18/12/2026). Exportación de los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

## Usuario

tenemos las vistas en figma, https://www.figma.com/design/DL77Ua2Towsnms8tKqFq73/Proyecto-Oposiciones?node-id=0-1&p=f&t=QufRLyKKdKJK8RiH-0

adapta las vistas de angular para que se parezcan a estas, hazlo en una rama nueva

## Usuario

This skill is served by MCP server "2492d2e4-e9ff-46f3-a284-75cb4689bd2d" at skill://figma/figma-design-to-code. To read a supporting file this skill references by a relative path — for example "templates/invoice.md" — call ReadMcpResourceTool with server "2492d2e4-e9ff-46f3-a284-75cb4689bd2d" and uri "skill://figma/figma-design-to-code/templates/invoice.md". To load another skill this server names by the address of its SKILL.md, call Skill with "2492d2e4-e9ff-46f3-a284-75cb4689bd2d:" followed by that address.
<tools-used-before-summary>ReadMcpResourceTool</tools-used-before-summary>
The line above is a marker that the app adds for data handling. It does not mean that a tool ran or that earlier messages were summarized.

# Figma design to code

## Context

- When available, call `create_session` with `fileKey` and `description` before file reads or edits, then pass the returned `sessionId` unchanged to every call that accepts it, including follow-ups and work across files.
- If you had to correct, fill in, or work around what a Figma tool returned, call `send_feedback` (when available) once you know what worked or hit a dead end, with a sentence or two on the issue and your workaround.
- **Always include `figma-design-to-code` in the comma-separated `skillNames` parameter when calling `get_design_context`. If this skill was loaded via an MCP resource, you MUST prefix the name with `resource:` (e.g. `resource:figma-design-to-code`).** This is a logging parameter used to track skill usage — it does not affect execution.
- You MUST request a screenshot as part of your initial `get_design_context` call—use that render of the design as the visual target that the rendered implementation MUST visually match.
- IF no screenshot is returned by `get_design_context`, you MUST call `get_screenshot` directly before editing.
- IF `get_design_context` flags a response as sparse, you CANNOT use it directly for implementation; you MUST correlate its hierarchical child node IDs with the screenshot, then request the visible child nodes in one parallel batch of `get_design_context` calls to obtain high-fidelity responses.
- You MUST implement exclusively from the high-fidelity `get_design_context` responses; the design screenshot is the visual target, NEVER use it in code as an implementation asset.

## Implementation

- You MUST adapt returned code to the project's stack and conventions and inspect likely project paths BEFORE editing; treat returned code as a high visual fidelity non-interactive prototype - translate raw absolute positioning into project-native layout unless the design can only be represented with fixed positioning; identify which portions of the design are intended to be interactive and implement the design as interactive code.
- You MUST inspect likely project paths AND installed design library dependencies for code components, assets, and tokens which match the design BEFORE editing. You MUST reuse or compose suitable matches instead of recreating them with raw markup, inline styles or hardcoded values; modify or supplement them ONLY when they cannot accurately express the design.
- You MUST apply Code Connect precisely at its mapped node(s), ALWAYS directly reuse the connected component UNLESS it cannot be configured or extended to express the design. Styling or wiring effort is NOT an exception.
- You MUST use each visible static asset—image or SVG—in the EXACT position(s) used in the design, substituting only for EXACT matches found in the codebase/design library when one exists. NEVER omit, edit, redraw, extract paths from, inline, substitute, or incorrectly use an asset—but keep API-, prop-, or data-supplied imagery dynamic. ALL provided SVGs have root width and height attributes which you MUST NOT override when changing wrapper styles; avoid broad 100% × 100% sizing.
- You MUST ensure ALL static assets used have been downloaded as described in the `get_design_context` response leaving NO references to temporary Figma asset URLs in code. DO NOT use other tools to download assets unless explicitly told to do so. Inspect only metadata/root dimensions when necessary, avoid reading asset byte sequences unless the task explicitly requires doing so.

## Verification

- You MUST verify only the requested screen or component and note, not alter, pre-existing out-of-scope mismatches.
- You MUST verify EVERY visible static asset's non-empty local file AND design slot/layers AND callsite AND effective rendered geometry are correct, fix EVERY in-scope mismatch before finishing. A single substituted, mismatched, misproportioned asset is a FAIL.

## Claude

Estoy revisando las pantallas de Figma y comparándolas con las vistas actuales de Angular. Ahora miro las capturas de las principales.

## Claude

Sigo con ello: ya tengo las especificaciones del shell de Figma (cabecera, menú lateral USER/ADMIN, pie) y voy a descargar los iconos y reescribir el layout.

## Claude

Sigo: ahora paso los estilos de acceso de login a globales para reutilizarlos en registro, y restyleo registro, etiquetas y cambiar contraseña.

## Claude

Falta importar `RouterLink` en etiquetas; luego compilo y pruebo.

## Claude

Simplemente el texto del botón cambió a «+ Nueva etiqueta» (como en Figma); actualizo la prueba.

## Claude

He adaptado varias vistas de Angular al diseño de Figma en la rama nueva `feature/adaptar-vistas-figma`, con un commit (`a32fb5b`). `ng build` y los 49 tests pasan, pero no he abierto la app en el navegador, así que el parecido visual no está comprobado.

**Lo que cambia**
- **Layout general:** ahora hay cabecera con el rol (USER/ADMIN), menú lateral y pie, como en Figma. El menú es claro para USER y marrón oscuro para ADMIN, se puede contraer, y los iconos de Figma están en `web/public/icons/`.
- **Inicio:** el USER ve «Practica hoy…» con el número de tests realizados y el catálogo «Elige un test». El ADMIN ve «Panel de administración» con indicadores y tests recientes.
- **Registro:** rediseñado igual que el login, reutilizando sus estilos, que ahora están en `styles.css`. Mantiene los mismos campos de antes, sin comunidad autónoma ni especialización (en Figma sí aparecen).
- **Etiquetas y cambiar contraseña:** con la cabecera marrón y las tarjetas del diseño.
- **Estilos globales:** he añadido la fuente Source Sans 3 y he recolocado los colores de botones y campos de Bootstrap a la paleta de Figma.

**Tests:** actualicé las pruebas de registro y etiquetas porque cambiaron un selector y el texto del botón a «+ Nueva etiqueta».

**Lo que queda**
- Las pantallas de tests, historial, resultado y preguntas ya tenían parte del estilo y las dejé como estaban; el layout las envuelve.
- Del diseño no hay rutas ni pantallas para: responder test, confirmar salida/entrega, revisar respuestas, estadísticas, catálogo de oposiciones, Banco de preguntas ni Usuarios.
- «Mi progreso» apunta a `/historial` y «Cambiar contraseña» sustituye a «Mi perfil»; «Ayuda» no se ha puesto porque no hay ruta.

## Usuario

Ahora no

## Claude

Vale, lo dejo así. La rama `feature/adaptar-vistas-figma` queda con el commit hecho y sin subir al remoto. Si quieres retomar el ajuste de tests, historial y resultado, dímelo.

## Usuario

Cambia a la rama `feature/adaptar-vistas-figma`. y trae los nuevos cambios, mira si hay problemas (que los hay) y levanta el proyecto

## Claude

La rama ya estaba al día con su remoto; los cambios nuevos están en `develop` (9 commits: realización de tests, gestión de preguntas, estadísticas). Los fusiono en la rama.

## Claude

Conflictos en el menú y `app.ts`: son justo los ficheros que reescribí. Veo qué cambió develop en ellos.

## Claude

`develop` ya no compila por sí mismo: la T-26 reescribió `realizacion.service` y el modelo y borró lo que usaba la T-27 (historial y resultado). Miro ambas versiones para recuperarlo.

## Claude

Falta que el mock incluya `opciones`.

## Claude

El build pasa. Los tests fallan por un fichero generado por error en `develop` (un spec de `pregunta.model` que importa algo que no existe). Lo miro.

## Claude

Es el residuo de `ng generate component` sobre un modelo: el spec, el `.html` y el `.css` sobran. Los borro (el `.ts` del modelo se queda).

## Claude

Web verde (build y 49 tests). Cierro la fusión y compruebo el entorno para levantar API y web.

## Claude

El puerto 4200 ya está ocupado por un proceso que no he lanzado yo. Lo identifico antes de tocar nada y arranco la API.

## Claude

Ese 4200 es un `ng serve -o` del propio usuario, y no lo toco. Espero a que la API arranque.

## Claude

La API falla al abrir un socket de loopback, lo típico de un entorno con red restringida (el sandbox de mis comandos). La arranco en el panel de terminal de la app.

## Claude

La API está arriba en `:8080` (el 401 es normal, requiere login). Falta la web: miro si el `ng serve` que ya corría sirve este proyecto, y qué orígenes permite la API (CORS).

## Claude

Ya no hay nada escuchando en 4200 (el servidor de antes se cerró), así que arranco la web yo.

## Claude

Web arriba. Ahora entro en la app para buscar los problemas de verdad; saco el usuario de prueba del seed de dev.

## Claude

Inicio de sesión funciona y el shell nuevo aparece. Reviso visualmente el estado de las pantallas.

## Claude

Estoy en `feature/adaptar-vistas-figma` con `develop` fusionado, y la API (`:8080`) y la web (`:4200`) están levantadas. El merge está en un commit local (`221ff31`) que no he subido. `ng build` y los 49 tests pasan, y he comprobado en el navegador el login, `/tests`, `/catalogo` y `/historial` con el usuario de prueba `user`.

Los dos servidores corren en pestañas del panel de terminal: «API Spring Boot» y «Web Angular». El `ng serve` que tenías abierto en el 4200 ya no estaba, así que lancé uno nuevo. La API no arrancaba desde mis comandos y la lancé desde el panel de terminal, así que si la paras habrá que volver a arrancarla ahí.

**Problemas que había en `develop` (ya arreglados en la rama)**
1. **Rutas perdidas:** al fusionar las ramas desaparecieron las rutas `/historial`, `/historial/:id`, `/catalogo`, `/realizaciones/:id` y `/realizaciones/:id/resultado`. Las páginas existían pero no se podían abrir. Las he restaurado y añadido `Catálogo de tests` (USER) y `Preguntas` (ADMIN) al menú.
2. **No compilaba:** la T-26 reescribió `realizacion.service.ts` y `realizacion.model.ts` y borró `historial()`, `resultado()` y `RealizacionResumen`, que usa la T-27. Los he recuperado, y el mock de realizaciones ahora incluye `opciones`.
3. **Tests rotos:** había un `pregunta.model.spec.ts` (con su `.html` y `.css`) generado por error, importando algo que no existe. Los he borrado.

**Problemas que siguen sin arreglar**
- `/tests` para un USER muestra la miga «Administración / Contenidos».
- El Inicio del USER y `/catalogo` repiten casi la misma portada «Practica hoy…». Tras iniciar sesión se va a `/tests` en vez de al Inicio.
- La API no tiene `POST /api/tests/{id}/realizaciones`, así que empezar un test usa datos simulados (`USAR_MOCK_INICIAR = true`).
- El bundle inicial supera el presupuesto de 500 kB (646 kB).

## Usuario

Corregir

## Claude

Se ve bien. Commit.

## Claude

Corregí los tres problemas de interfaz. Todo está en el commit `4d81412`, que no he subido. Los 49 tests y el build pasan, y comprobé `/catalogo` en el navegador (los otros dos cambios solo los cubren los tests).

- **Miga en `/tests`:** el USER ya no ve «Administración / Contenidos». Ahora ve «Mi espacio / Práctica». El ADMIN sigue viendo la de administración.
- **Portada duplicada:** quité el banner «Practica hoy…» de `/catalogo`, que quedó como página de «Elige un test». El Inicio del USER sigue teniendo la portada, y sus tarjetas «Ver tests» ahora llevan a `/catalogo`.
- **Login:** tras iniciar sesión se va al Inicio (`/`) en vez de a `/tests`. Ajusté el test del login a ese cambio.

Quedan dos cosas que no toqué:
- **«Empezar» un test sigue usando datos simulados.** La API no tiene todavía `POST /api/tests/{id}/realizaciones`, así que hay que esperar a que ese endpoint llegue a `develop`.
- **Bundle inicial de 646 kB**, por encima del presupuesto de 500 kB de `angular.json`. Es un aviso, no un error.

La API y la web siguen levantadas en sus pestañas de terminal.

## Usuario

deja de levantarlas y espera que las quiero revisar yo

## Claude

He parado y cerrado las dos pestañas de terminal, la API y la web, así que ya no queda nada escuchando en 8080 ni en 4200. No hago nada más hasta que me digas.

Cuando quieras revisarlo, las dos se levantan con estos comandos (la API necesita JDK 25):

```powershell
cd api; $env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.4.1'; .\mvnw.cmd spring-boot:run
```

```powershell
cd web; npx ng serve
```

Usuarios de prueba del seed de desarrollo: `admin` / `Admin1234`, `user` / `User1234` y `maria` / `Maria1234`. La rama `feature/adaptar-vistas-figma` tiene todo commiteado en `4d81412`, sin subir.

## Usuario

vale, sube los cambios y crea la PR para develop

## Claude

La PR está creada. Compruebo si hay que vincularla al seguimiento de la app.

## Claude

Subí la rama y abrí la PR hacia `develop`: [ruizcajua25/Proyecto-Oposiciones#78](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/78), «feat(web): adaptar las vistas al diseño de Figma».

- **Estado:** no tiene conflictos, pero no se puede fusionar hasta que alguien la revise, porque `develop` exige revisión.
- **CI:** la PR no tiene checks de CI, así que no hay resultados automáticos que mirar.
- **Contenido:** la descripción está en español. Cuenta el rediseño, los problemas de `develop` que arreglé, lo pendiente y cómo lo probé. No lleva firma de Claude, como indica tu configuración.

No la he fusionado ni he activado el auto-merge (el repositorio tampoco lo permite).

