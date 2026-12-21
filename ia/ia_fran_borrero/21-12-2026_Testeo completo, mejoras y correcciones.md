# Testeo completo, mejoras y correcciones

Conversación con Claude Code (21/12/2026). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

## Usuario

/run

## Claude

Levanté la API (Spring Boot, perfil `dev` con H2) y la web (Angular) en segundo plano, esperé a que respondieran (API 401 en el login, web 200) y di las URLs, la consola H2 y los usuarios de prueba.

## Usuario

haz un testeo completo de la aplicación y dame una lista con los fallos que encuentras. Explica brevemente los fallos

## Claude

Ejecuté los tests de la API (todos correctos) y de la web (69 correctos), compilé la web, probé unos 60 casos de la API con curl (login, registro, permisos por rol, CRUD de etiquetas, preguntas y tests, composición de tests, realizaciones, repaso y estadísticas) y recorrí la web con el navegador como USER y como ADMIN. Encontré seis fallos, ninguno crítico:

1. Una ordenación (`sort`) por una propiedad inexistente devuelve 500 en lugar de 400.
2. El tiempo límite del simulacro solo lo controla el navegador; el servidor no lo comprueba al finalizar.
3. Se puede iniciar varias veces el mismo test y quedan realizaciones «En curso» acumuladas.
4. La API acepta preguntas con respuestas de texto repetido o con todas las respuestas marcadas como correctas.
5. El campo de acceso dice «Correo electrónico», pero el backend también acepta el nombre de usuario.
6. Textos y diseño: el formulario de preguntas dice «marca una como correcta» aunque se pueden marcar varias, y la tabla del historial se desborda en pantallas estrechas.

Añadí varias observaciones que pueden ser intencionadas: borrar una etiqueta en uso la quita de los tests sin avisar, `/api/estadisticas` responde al ADMIN aunque la web lo restringe, `/tests` y `/catalogo` se parecen mucho y el token se guarda en `localStorage`. Confirmé también que borrar un test es un borrado lógico (pasa a borrador), como indica la regla RN-08.

## Usuario

he encontrado dos mejoras para hacer:

* hacer un filtrado en la seccion de preguntas del administrador, buscar por enunciado, buscar por fechas y ordenar por test asociados
* Borrar la seccion de historial en administrador ya que no hace tests

haz cada una en una rama diferente y crea la issue para subirlas a kanvan

## Claude

Creé las issues #151 (filtros de preguntas) y #152 (quitar el historial del administrador) en el tablero «Tareas comunitarias», con el formato de las issues anteriores, y una rama para cada una a partir de `develop`.

- Filtros (rama `151-filtros-preguntas-admin`): `GET /api/preguntas` acepta ahora `texto`, `desde`, `hasta` y `sort=numeroTests,asc|desc`. En la web, `/preguntas` tiene buscador dinámico por enunciado, rango de fechas, selector de orden y botones Buscar y Limpiar. Añadí tests de integración en la API y tests de la página.
- Historial (rama `152-quitar-historial-admin`): quité «Historial» del menú del administrador y restringí las rutas `/historial` y `/historial/:id` al rol USER. Añadí un test del menú.

Verifiqué ambas en el navegador y con los tests. Dejé los commits en local y pregunté antes de subirlos.

## Usuario

Subir y abrir PRs

## Claude

Subí las dos ramas y abrí los pull requests #153 y #154 contra `develop`, asignados al usuario y con etiquetas, sin línea de atribución a Claude.

## Usuario

arregla el fallo del sort inválido que da 500

## Claude

Creé la issue #155 y la rama `155-sort-invalido-400`. La causa era que Spring Data lanza una excepción de «propiedad inexistente» que nadie trataba como error del cliente. Añadí un manejador en `GlobalExceptionHandler` que, en ese caso, responde 400 con un mensaje genérico que no expone detalles internos; el resto de errores sigue dando 500. Añadí tres tests y pasaron los 139 de la API.

## Usuario

Subir y abrir PR

## Claude

Subí la rama y abrí el pull request #156 contra `develop`.

## Usuario

(Captura de las tarjetas de «Elige un test» del inicio.) cuando cambio entre botones se ve asi y pierde la forma de la caja, hazlo para que no se cambie, utiliza alguna rama que exista sobre esto

## Claude

El problema estaba en el inicio, no en el catálogo. Al elegir Simulacro, el texto «Simulacro con tiempo» es más largo y el botón «Empezar →» se partía en dos líneas, con lo que la tarjeta crecía. Reutilicé la rama existente `63-extra-modo-simulacro-con-cronómetro-o-modo-práctica` (la del modo simulacro), que estaba por detrás de `develop`, y la puse al día. Hice que el botón no se parta ni se encoja y que el texto del modo ceda el espacio. Comprobé en el navegador que la altura de la tarjeta no cambia al alternar el modo y pasaron los 75 tests de la web.

## Usuario

Subir y abrir PR

## Claude

Subí la rama y abrí el pull request #157 contra `develop`, enlazado a la issue #137 como «relacionado».

## Usuario

sube las conversaciones sobre este proyecto, ademas renombra la carpeta a ia_fran_borrero

## Claude

Creé la rama `docs/ia-fran-borrero` desde `develop`, renombré `ia/ia_fran` a `ia/ia_fran_borrero`, actualicé la referencia del `README.md` y añadí esta conversación.
