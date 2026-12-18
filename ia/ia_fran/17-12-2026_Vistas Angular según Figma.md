# Vistas Angular según Figma

Conversación con Claude Code (17/12/2026). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales. Las respuestas de Claude se reproducen tal cual.

## Usuario

Las vistas del proyecto están diseñadas en Figma ([Proyecto-Oposiciones](https://www.figma.com/design/DL77Ua2Towsnms8tKqFq73/Proyecto-Oposiciones)). Adapta las vistas de Angular para que se asemejen a ese diseño, trabajando en una rama nueva.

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

Ahora no, gracias.

## Claude

Vale, lo dejo así. La rama `feature/adaptar-vistas-figma` queda con el commit hecho y sin subir al remoto. Si quieres retomar el ajuste de tests, historial y resultado, dímelo.

## Usuario

Cambia a la rama `feature/adaptar-vistas-figma`, incorpora los últimos cambios, identifica los problemas que existan y levanta el proyecto.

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

Corrige los problemas detectados.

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

Detén los servidores y espera: quiero revisar el resultado yo mismo antes de continuar.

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

De acuerdo. Sube los cambios y crea la Pull Request hacia `develop`.

## Claude

La PR está creada. Compruebo si hay que vincularla al seguimiento de la app.

## Claude

Subí la rama y abrí la PR hacia `develop`: [ruizcajua25/Proyecto-Oposiciones#78](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/78), «feat(web): adaptar las vistas al diseño de Figma».

- **Estado:** no tiene conflictos, pero no se puede fusionar hasta que alguien la revise, porque `develop` exige revisión.
- **CI:** la PR no tiene checks de CI, así que no hay resultados automáticos que mirar.
- **Contenido:** la descripción está en español. Cuenta el rediseño, los problemas de `develop` que arreglé, lo pendiente y cómo lo probé. No lleva firma de Claude, como indica tu configuración.

No la he fusionado ni he activado el auto-merge (el repositorio tampoco lo permite).

