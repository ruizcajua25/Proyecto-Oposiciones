## Usted

> que toca hoy?

## Claude

> Hoy es 16-dic, así que estás en el hito **H1 (Núcleo API, 15–17 dic)**. La entrega es el 23-dic a las 11:00 y el feature freeze es el 22-dic a las 18:00.
>
> **Estado de T-16 (CRUD de etiquetas, API + Web):** el último commit ya trae API y Web. Incluye el controller, el service, los DTOs, el manejo de errores, los tests, y la página y el formulario de etiquetas en Angular. La rama está limpia y subida a origin.
>
> **Lo que toca hoy:**
>
> 1. **Cerrar T-16:** abrir la PR hacia `develop` si aún no existe. Según `Kanban.md`, "En revisión" admite como máximo 2 tarjetas en total. Antes de empujar la tuya, mira si hay alguna PR pendiente que revisar. Revisar tiene prioridad sobre empezar.
> 2. **T-17 – API CRUD de tests con paginación y filtros** (5 h, H1). Ya existe la rama remota `feature/22-crud-tests-con-paginación-y-filtros`, que parece ser el punto de partida.
> 3. **Después, T-18 y T-19** (H2, desde el 17-dic): la gestión de tests en la web y asociar preguntas a un test con puntuación.
>
> No he comprobado si la PR de T-16 está abierta. Tampoco he mirado el estado real del tablero en GitHub, solo `Kanban.md`.
>
> ¿Quieres que empiece T-17 o que revise primero el estado de la PR de T-16?

## Usted

> t-16

## Claude

> T-16 ya está terminada: la PR #56 (`feat(etiquetas): añadir gestión de etiquetas basada en roles`) se fusionó hoy a las 12:12 UTC. Tu rama no tiene commits pendientes respecto a `develop`.
>
> Lo siguiente es T-17 (API CRUD de tests con paginación y filtros). Para empezarla hay que salir de esta rama, así que haría esto:
>
> 1. Cambiar a `develop` y hacer pull. Ya incluye T-16, T-14 y T-10.
> 2. Crear `feature/T-17-crud-tests` desde ahí.
>
> Dime si lo hago y arranco con T-17. También puedo borrar antes la rama local `feature/T-16-crud-etiquetas`, que ya está fusionada.

## Usted

> no borres ramas, haz el t-17

## Claude

> Sigo con T-17: ya creé la rama `feature/T-17-crud-tests` y estoy terminando de revisar el código que voy a usar antes de escribir el CRUD.
>
> Ahora escribo el código.
>
> El último comando era demasiado largo para el shell, así que no corrió; los DTOs, el repositorio y las specs sí están listos. Sigo con el resto usando las herramientas de archivo.
>
> `develop` no compila: el merge de T-14 dejó `SecurityConfig` sin los imports de CORS, y eso no tiene que ver con mi cambio. Añado esos imports, porque sin ellos no puedo ejecutar los tests.
>
> T-17 está hecha en `feature/T-17-crud-tests` (salí de `develop`, sin borrar ninguna rama). Mis 15 tests nuevos pasan. La suite completa da 45 tests y 3 fallos, todos de `RegistroUsuarioTest`, que no toqué. No he hecho commit.
>
> **Qué hace**
>
> - `GET /api/tests` es un listado paginado. Admite `nombre` (contiene, sin distinguir mayúsculas), `etiquetaId`, `activo`, `page`, `size` y `sort`.
>   - Por defecto ordena por nombre y limita `size` a 100.
>   - El USER siempre ve solo los activos. `activo` solo lo respeta el ADMIN.
>   - Los `%` y `_` del filtro por nombre se tratan como texto literal.
> - `GET /api/tests/{id}` devuelve el detalle: etiquetas, creador, fechas, nº de preguntas y puntuación máxima. Un test inactivo da 404 al USER.
> - `POST`, `PUT` y `DELETE` son solo para ADMIN.
>   - El alta devuelve 201 con `Location`.
>   - Una etiqueta inexistente da 404.
>   - El borrado pone `activo=false`, no elimina la fila.
> - Todo devuelve DTOs. Los errores salen como Problem Details.
>
> **N+1:** el listado hace dos consultas, la página de tests y luego sus etiquetas con `@EntityGraph`. Lo hice así porque paginar sobre un fetch de colección obliga a Hibernate a paginar en memoria. El detalle usa un fetch join de etiquetas y creador. Un test compara las sentencias SQL con 2 y con 10 tests y comprueba que son las mismas.
>
> **Dos cosas que ya estaban rotas en `develop`**
>
> 1. **`SecurityConfig` no compilaba.** Al fusionar T-14 se perdieron los imports de CORS. Los añadí, es lo único que cambié fuera de T-17.
> 2. **Los 3 fallos de `RegistroUsuarioTest`.** Dan 500 en vez de 409. Hay dos manejadores globales de errores, [ApiExceptionHandler.java](api/src/main/java/com/example/proyecto_oposiciones_api/error/ApiExceptionHandler.java) (de T-10) y `GlobalExceptionHandler` (de T-14), y creo que chocan. No lo he comprobado. Lo normal sería unificarlos en uno.
>
> Hasta que haya login con JWT (T-11), el creador del test sale del username autenticado y debe existir en la tabla de usuarios con rol ADMIN.

## Usted

> Haz un commit de los cambios del árbol de trabajo con un mensaje adecuado.

## Claude

> Hecho el commit `7cfff57` en `feature/T-17-crud-tests`: `feat(tests): añadir CRUD de tests con paginación y filtros (T-17)`.
>
> Incluye los 10 archivos de T-17, con el arreglo de imports de `SecurityConfig`, y el árbol de trabajo queda limpio. Git avisó de que cambiará LF por CRLF al tocar esos archivos, pero no afecta al commit. No lo he subido a origin ni he abierto la PR.

## Usted

> solo para estar seguros, cumple con:
>
> Alta, edición, consulta y borrado lógico de tests (solo `ADMIN` gestiona; `USER` consulta los activos). Listado paginado con filtro por nombre y etiqueta. Usar grafo de entidad para cargar etiquetas en el listado y otra estrategia en el detalle.
> Criterios de aceptación
>
> - Devuelve DTOs, nunca entidades; listado con `Pageable`.
>   El listado no genera el problema N+1 (verificado en el log SQL).
>   Borrar un test lo marca como inactivo y deja de aparecer para los USER.
>   Validación con Bean Validation y errores con Problem Details.

## Claude

> Cumple los cuatro criterios y la descripción, con una salvedad: el N+1 lo verifiqué contando sentencias SQL, no leyendo el log a mano.
>
> | Requisito                                                      | Estado                                                                                                                                                                                                                                                                                                                                                                                   |
> | -------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
> | Alta, edición, consulta y borrado lógico                       | Cumple. `POST`, `PUT`, `GET` y `DELETE` en `/api/tests`.                                                                                                                                                                                                                                                                                                                                 |
> | Solo ADMIN gestiona, USER consulta los activos                 | Cumple. `@PreAuthorize("hasRole('ADMIN')")` en `POST`, `PUT` y `DELETE`. El USER recibe 403 al intentar gestionar, y el listado y el detalle de un test inactivo no se le muestran (404). Hay tests de ambos casos.                                                                                                                                                                      |
> | Listado paginado con filtro por nombre y etiqueta              | Cumple.                                                                                                                                                                                                                                                                                                                                                                                  |
> | Grafo de entidad en el listado y otra estrategia en el detalle | Cumple. El listado usa `@EntityGraph(attributePaths = "etiquetas")`, y el detalle un `join fetch` en `@Query`.                                                                                                                                                                                                                                                                           |
> | DTOs, nunca entidades; listado con `Pageable`                  | Cumple.                                                                                                                                                                                                                                                                                                                                                                                  |
> | Sin N+1 en el listado, verificado en el log SQL                | Cumple. El test `elListadoNoGeneraN1` compara las sentencias SQL con 2 y con 10 tests y son las mismas. Ahora lo he comprobado también en el log con `show-sql`: el listado lanza una consulta de tests con los filtros y otra que trae las etiquetas con un join. Los `select ... test_preguntas` que salen en el log son del `deleteAll()` de la preparación del test, no del listado. |
> | Borrar marca inactivo y desaparece para los USER               | Cumple. `DELETE` pone `activo=false` y la fila sigue en la BD. Hay test del 404 y del listado.                                                                                                                                                                                                                                                                                           |
> | Bean Validation y Problem Details                              | Cumple. El nombre admite 3–150 caracteres y la descripción hasta 1000. Los errores 400, 404 y 403 salen como `application/problem+json`.                                                                                                                                                                                                                                                 |
>
> El alta con `USER` también devuelve 403 y no 422, porque `@PreAuthorize` corta antes. La comprobación de rol ADMIN dentro del servicio es una segunda barrera.
>
> Los 3 fallos de `RegistroUsuarioTest` son los que ya vienen de `develop`, y siguen sin arreglar.

## Claude

> Según las normas del equipo, las ramas `feature/*` van contra `develop`, así que abro la PR contra `develop` y no contra `main`.
>
> La PR de T-17 está abierta y lista para revisar, no como borrador. Está vinculada a esta sesión y aún no tiene checks de CI.
>
> https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/59
>
> La abrí contra `develop` y no contra `main`, que era la base del comando. Las normas del equipo dicen que las ramas `feature/*` van siempre contra `develop` y que `main` solo recibe el merge final de `develop`. Si de verdad la querías contra `main`, dímelo y la cambio de base.
>
> El tablero exige 2 aprobaciones y el autor no cuenta como aprobador. Según `Kanban.md`, "En revisión" admite como máximo 2 tarjetas en total, así que conviene revisar PRs ajenas antes de empezar T-18.

## Usted

> por cierto el diseño de las vistas las tenemos en figma, como te las puedo pasar para que las tengas de contexto?

## Claude

> Hay varias formas. Te las ordeno de más a menos fiable:
>
> 1. **Conector de Figma (MCP).** Es la mejor opción si lo puedes instalar. Con él leo los frames directamente, con medidas, colores, tipografías y componentes. Puedo buscarlo en el registro de conectores y proponértelo, y tú lo autorizas con tu cuenta.
> 2. **Exportar los frames a imagen o PDF.** Es lo más simple y no necesita ningún permiso. En Figma, selecciona los frames, usa _Export_ y elige PNG a 2x o PDF. Déjalos en una carpeta del repo, por ejemplo `web/docs/figma/` o `docs/diseno/`, con nombres que indiquen la pantalla, como `T-18_listado-tests.png`. Los leo como imágenes. Sirve para maquetar, pero pierdo los valores exactos de espaciado y color.
> 3. **Enlace al archivo de Figma.** Lo puedo abrir en el navegador integrado de la app. Solo funciona si el enlace es público o si inicias sesión tú en ese navegador. Los prototipos canvas se leen peor por texto, así que lo usaría como apoyo.
>
> Para T-18 (gestión de tests) y T-19 te recomiendo la opción 1 y, si no se puede, la 2 con solo los frames de T-06 (gestión de tests y etiquetas).
>
> Si quieres que busque el conector, dímelo.

## Usted

> como hago la 1

## Claude

> Existe un conector oficial de Figma y te he puesto una tarjeta con el botón **Connect**. Los pasos son:
>
> 1. **Pulsa Connect** en la tarjeta de Figma. Si no te sale, ve a los ajustes de conectores de la app, busca "Figma" y añádelo.
> 2. **Inicia sesión en Figma** cuando se abra la ventana y acepta los permisos. Hace falta una cuenta con acceso al archivo del proyecto. Si el archivo es de Juan, que te invite o te dé permiso de ver.
> 3. **Pásame el enlace del frame.** En Figma, haz clic derecho en el frame (por ejemplo el listado de tests de T-06) y elige _Copy link to selection_. Con ese enlace puedo leer el diseño, ver una captura y sacar colores, tipografías y espaciados. Es mejor enlazar frame a frame que el archivo entero.
> 4. **Sesión nueva si hace falta.** Es posible que las herramientas del conector solo aparezcan en un chat nuevo. Si no las veo, abre otra sesión y pégame ahí los enlaces.
>
> No he podido comprobar que Figma te dé acceso al archivo del equipo. Si no te deja, la alternativa es exportar los frames a PNG y guardarlos en el repo.

## Usted

> ahora?

## Claude

> Sí, el conector de Figma ya funciona. Me identifica con tu cuenta (handle "Fran", plan de estudiante) y tengo cargadas las herramientas para leer diseños: contexto de diseño, capturas y estructura de frames.
>
> Me falta el enlace al archivo. Haz clic derecho en el frame que quieras y elige _Copy link to selection_. Para T-18, el frame del listado y el del formulario de alta/edición de tests de T-06. Con enlaces a un frame concreto puedo leer ese diseño y traducirlo a Angular. Con el enlace al archivo entero solo puedo listar las páginas.
>
> Si el archivo es de Juan o de otro compañero, tu cuenta necesita al menos permiso de ver. Si al abrirlo me da error de acceso, dímelo y lo diagnostico.
>
> Un detalle de la cuenta: el correo asociado a Figma es del centro (`...@triana.salesianos.edu`) y no el de este proyecto. Si el archivo del equipo está compartido con otro correo, tendrás que pedir acceso con este.

## Usted

> haz la t-18

## Claude

> Sigo con T-18: ya tengo el modelo, el servicio y los DTOs web. Ahora escribo la página de listado y el formulario.
>
> No hay `node_modules`, así que instalo las dependencias para poder compilar y ejecutar los tests.
>
> T-18 está implementada en `feature/T-18-gestion-tests`, creada desde `develop` ya con la PR #59 fusionada. Los 26 tests de Angular pasan (20 ya existentes y 6 de tests nuevos) y `ng build` compila. No he hecho commit.
>
> **Qué hay**
>
> - **Listado `/tests`:** paginado de 10 en 10, con filtros por nombre y etiqueta, y botones Buscar y Limpiar.
>   - El ADMIN además filtra por estado (activos o inactivos) y ve Nuevo, Editar y Eliminar. Eliminar pide confirmación porque el borrado es lógico.
>   - El USER solo consulta y nunca envía el filtro de estado.
>   - Si borras el último elemento de una página, retrocede una página.
> - **Formulario `/tests/nuevo` y `/tests/:id/editar`:** Reactive Forms con nombre (3–150) y descripción (hasta 1000). Las etiquetas se eligen con casillas.
>   - Los errores del servidor salen en el campo o arriba.
>   - Un USER ve un aviso y no se hace ninguna petición.
> - `TestService`, los modelos `Test` y `Pagina`, el enlace en la home y el `id` de la ruta como `input()` (`withComponentInputBinding` en `app.config.ts`).
>
> **Pendientes**
>
> 1. **Rutas sin AuthGuard.** El criterio "rutas protegidas por AuthGuard (rol ADMIN)" no se cumple todavía, porque depende de T-12 (Chema) y `core/guards` está vacío. Dejé `TODO(T-12)` en las 3 rutas, igual que en etiquetas. Mientras tanto, el formulario avisa a los no admin y el backend responde 403.
> 2. **Sin Figma.** No me pasaste ningún enlace, así que seguí el estilo de la página de etiquetas (Bootstrap, listas, avisos). Si me das los frames de T-06 ajusto la maquetación.
> 3. **Aviso de tamaño del build.** El bundle inicial supera el presupuesto de 500 kB en 74 kB. Ya pasaba antes y no depende de esta tarea.
>
> **Un cambio fuera del alcance:** el backend manda los errores de validación en `invalid-params`, pero el helper web de errores solo leía `errors`. Añadí `erroresPorCampo()` en `mensaje-error-http.ts`, que acepta ambos. La página de etiquetas sigue leyendo `errors`, así que seguramente nunca muestra esos errores de campo en un 400. No lo he tocado.

## Usted

> Ver Figma primero

## Claude

> Pásame el enlace y lo reviso: en Figma, clic derecho en el frame, _Copy link to selection_. Con uno por pantalla me basta:
>
> 1. El listado de tests (T-06), con filtros y paginación.
> 2. El formulario de alta y edición de tests.
>
> Si me das el enlace al archivo entero, solo puedo listar las páginas y buscar los frames yo, así que te pediría luego el enlace concreto. No toco nada del código hasta verlo.

## Usted

> https://www.figma.com/design/DL77Ua2Towsnms8tKqFq73/Proyecto-Oposiciones?node-id=0-1&p=f&t=ALo2UncdJuPcJFhX-0

## Claude

> He visto los cuatro frames de gestión de tests: listado, crear, editar y confirmar eliminación. Lo que hice de T-18 se parece poco al diseño, y en varios puntos el diseño no encaja con el modelo de datos actual.
>
> **Qué pide el diseño y qué tengo**
>
> | Diseño                                                                                                                                                          | Lo que hay ahora                                                  |
> | --------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- |
> | Tabla con Test, Categoría, Estado (Publicado/Borrador), Editado (fecha) y Acciones                                                                              | Lista de tarjetas con nombre, etiquetas e "Inactivo"              |
> | Filtros: buscar por título, selector de estado y chips rápidos ("Borradores", "Constitución")                                                                   | Nombre, etiqueta y estado en un formulario                        |
> | "Mostrando 1–3 de 5 tests", `1 / 2` y Anterior/Siguiente, con 3 por página                                                                                      | 10 por página y "Página X de Y"                                   |
> | Cabecera con botones **Etiquetas** y **+ Crear test**, y subtítulo "5 tests · 3 publicados · 2 borradores"                                                      | Solo el botón Nuevo test                                          |
> | Eliminar en un modal ("Esta acción no se puede deshacer")                                                                                                       | Confirmación dentro de la fila                                    |
> | Formulario de dos columnas: preguntas a la izquierda (enunciado, 4 opciones, puntuación) y "Datos del test" a la derecha (título, categoría, estado, etiquetas) | Formulario simple con nombre, descripción y casillas de etiquetas |
> | Barra lateral y cabecera de la app (rol ADMIN)                                                                                                                  | No existe, es el menú por rol de T-12                             |
>
> **Desajustes con el backend**
>
> - **Estado Publicado/Borrador.** El modelo solo tiene `activo`. Para encajarlo, Publicado sería `activo=true` y Borrador `activo=false`. Pero entonces "Borrador" y el borrado lógico significarían lo mismo. Tampoco hay forma de pasar un test de borrador a publicado desde el formulario.
> - **Categoría.** No existe como campo. Lo más cercano es una etiqueta, pero el formulario muestra categoría y etiquetas por separado.
> - **Descripción.** El diseño no la tiene y la API sí.
> - **"Editado" y el recuento de publicados/borradores.** El listado de la API no devuelve `fechaModificacion` ni los totales, así que haría falta ampliar T-17.
> - **Preguntas dentro del formulario.** Crear y editar preguntas y puntuaciones ahí es T-19 (asociar preguntas) y el banco de preguntas de Chema. En T-18 solo cabe la parte derecha, "Datos del test".
> - **Eliminar.** El texto "no se puede deshacer" contradice el borrado lógico que pedía el Kanban.
>
> **Mi recomendación para T-18:**
>
> 1. Rehacer el listado como tabla con el estilo del diseño.
> 2. Dejar el formulario solo con "Datos del test", con título, etiquetas y estado.
> 3. Cambiar el texto del modal para que diga que el test deja de estar disponible.
> 4. Dejar categoría, preguntas y la barra lateral para T-19 y T-12.
>
> Quedan dos decisiones tuyas o del equipo: si Borrador equivale a `activo=false` y si quieres que amplíe la API con la fecha de edición.
>
> Aún no he tocado el código, y las capturas están descargadas en el directorio temporal de la sesión, no en el repo.

## Usted

> que tengo que decidir entonces?

## Claude

> Son tres decisiones, de más a menos importante.
>
> **1. ¿Qué significa "Borrador" y qué hace "Eliminar"?**
>
> Ahora mismo el modelo solo tiene `activo`, y el borrado lógico también lo deja en `false`. Hay dos salidas:
>
> - **A. Borrador = `activo=false`.** No cambia el backend. Un test en borrador y uno eliminado serían iguales, así que un test eliminado reaparecería en "Borradores" y el modal tendría que decirlo.
> - **B. Añadir un campo de estado propio** (por ejemplo `BORRADOR`, `PUBLICADO`, `ELIMINADO`) y tocar T-17. Es lo que el diseño parece querer, pero es más trabajo y afecta a la entidad que ya está fusionada.
>
> Mi recomendación es A, porque estamos a 16-dic y el feature freeze es el 22.
>
> **2. ¿Ampliamos la API para el listado?**
>
> El diseño enseña la columna "Editado" y el resumen "3 publicados · 2 borradores". Para eso habría que añadir `fechaModificacion` al DTO del listado y un contador por estado. Es un cambio pequeño, de una hora o menos. Mi recomendación es hacerlo.
>
> **3. ¿Cuánto del diseño entra en T-18?**
>
> - **A. Solo el listado y los "Datos del test"** (título, etiquetas, estado). Las preguntas y la categoría quedan para T-19, y la barra lateral para T-12. Es lo que recomiendo, porque lo demás depende de tareas de otras personas.
> - **B. Maquetar también la columna de preguntas** aunque no guarde nada todavía. Se ve completo, pero no funciona y hay que rehacerlo en T-19.
>
> La categoría la dejaría fuera: no existe en el modelo y las etiquetas ya cubren esa función. Si el equipo la quiere como campo aparte, es una decisión de Juan como líder.
>
> Si dices "las tres recomendadas", rehago T-18 con A, ampliación de la API y A. Si quieres validar lo de la categoría y el estado con el equipo antes, avísame y lo dejo parado.

## Usted

> las 3 recomendadas

## Claude

> El backend ya está ampliado y sus 20 tests pasan. Figma no define variables de diseño, así que saco los colores de las capturas y luego rehago el listado y el formulario.
>
> Bootstrap está cargado globalmente. Primero los estilos y el modelo, y después las dos páginas.
>
> T-18 está rehecha según Figma con las tres decisiones recomendadas. Pasan los 20 tests de backend de `TestControllerTest` y los 30 de Angular, y `ng build` compila. No lo he visto en pantalla ni lo he commiteado.
>
> **Backend (ampliación de T-17)**
>
> - `TestRequest` acepta `activo` (opcional): en el alta, si falta, el test se crea activo; en la edición, si falta, no cambia.
> - El listado devuelve `fechaEdicion`, que es la última modificación o, si nunca se editó, la fecha de creación.
> - Nuevo `GET /api/tests/estado`, solo ADMIN, con el recuento `{total, publicados, borradores}`.
> - Son cinco tests nuevos.
>
> **Web**
>
> - **Listado `/tests`:** cabecera oscura con los botones Etiquetas y + Crear test, y el resumen "5 tests · 3 publicados · 2 borradores".
>   - Tabla con Test, Etiquetas, Estado (Publicado/Borrador), Editado (por ejemplo "12 jun") y Acciones.
>   - Filtros por título, etiqueta y estado, "Mostrando 1–3 de 5 tests", y paginación `1 / 2` con Anterior y Siguiente.
>   - Eliminar abre un modal. El texto del modal dice que el test pasa a borrador, no "no se puede deshacer", porque el borrado es lógico.
>   - El USER ve la tabla sin Estado, sin resumen y sin botones.
> - **Formulario:** solo "Datos del test", con título, descripción, estado (un test nuevo empieza como Borrador) y etiquetas como botones de selección.
> - Colores del diseño en `styles.css`. Figma no define variables, así que los saqué de las capturas y son aproximados.
>
> **Qué queda fuera, tal como acordamos**
>
> - La columna de preguntas del formulario, que es T-19.
> - La barra lateral y el AuthGuard, que son T-12. Las rutas siguen con `TODO(T-12)`.
> - La categoría. En su columna muestro las etiquetas.
>
> El bundle inicial ya excedía el presupuesto de 500 kB y ahora lo supera en 92 kB (antes 74). El aumento viene de registrar el idioma español para las fechas.
>
> Dos cosas pendientes: no he abierto la app en el navegador, así que el aspecto está sin comprobar contra Figma. Y todo está sin commitear en `feature/T-18-gestion-tests`, con los cambios del backend mezclados con los del front. Puedo separarlos en dos commits.

## Usted

> Verlo en pantalla

## Claude

> Sin login (T-11) la API real no sirve aquí, así que monto un mock temporal solo en el front con rol ADMIN, y después lo borro y revierto los cambios.
>
> Los dos primeros bloques coinciden con el diseño. Ahora el formulario de edición.
>
> Falta una cosa: la etiqueta seleccionada ("Constitución") apenas se distingue de las demás, solo por el borde. Lo arreglo y de paso alineo la descripción de la tabla.
>
> Ahora se ve clara la selección. Detengo el servidor y deshago todo lo temporal: el mock, el rol ADMIN por defecto y el `launch.json`.
>
> Lo he visto en el navegador de la app y se parece bastante al diseño de Figma. Los datos eran falsos, con un mock solo en el front y rol ADMIN, porque no hay login ni API accesible todavía.
>
> **Qué comprobé**
>
> - **Listado:** coincide con el frame: cabecera oscura con Etiquetas y + Crear test, resumen "5 tests · 3 publicados · 2 borradores", filtros, tabla con numeración, estados y fechas ("12 jun"), y paginación.
> - **Modal de eliminar:** el aviso en rojo con el nombre del test y los botones Cancelar y Eliminar test. El texto es el nuestro, que dice que pasa a borrador.
> - **Formulario de edición:** carga el test, con estado y etiquetas.
>
> **Dos retoques tras verlo**
>
> - La etiqueta seleccionada solo se distinguía por el borde. Ahora lleva relleno crema, borde naranja y un ✓.
> - La descripción bajo el título quedaba descolocada. Ahora está alineada con el título.
>
> **Limitaciones de lo que vi**
>
> - Solo en una ventana de 800 px de ancho. En escritorio no lo he comprobado, y con ese ancho la tabla tiene su propio scroll.
> - El diseño tiene tipografía propia y la barra lateral, que no he reproducido. Los colores los saqué de las capturas, así que son aproximados.
>
> Retiré todo lo temporal: el mock, el rol ADMIN por defecto, el servidor y el `launch.json`. No quedan restos en el código y los 30 tests de Angular siguen pasando. Todo lo de T-18 sigue sin commitear en `feature/T-18-gestion-tests`.

## Usted

> me puedes explicar que hace esto: TestControllerTest.java

## Claude

> `TestControllerTest` es el test de integración de la API de tests (T-17, ampliada en T-18). Está en [TestControllerTest.java](api/src/test/java/com/example/proyecto_oposiciones_api/test/TestControllerTest.java). Hace peticiones HTTP simuladas a `/api/tests` y comprueba que el controlador, el servicio, la seguridad y la base de datos responden como pide el Kanban.
>
> **Cómo está montado**
>
> - `@SpringBootTest` + `@AutoConfigureMockMvc`: arranca la aplicación entera, con la BD H2 en memoria del perfil `dev`. `MockMvc` lanza las peticiones sin abrir un puerto real.
> - `@Transactional` en la clase: cada test se deshace al terminar, así que no se contaminan entre ellos.
> - `@BeforeEach crearAdmin()`: guarda en la BD un usuario `admin-tests` con rol ADMIN. Hace falta porque, al crear un test, el servicio busca al creador por su username en la tabla de usuarios.
> - `@WithMockUser(username=..., roles=...)`: simula que hay alguien autenticado con ese rol, ya que todavía no hay login con JWT.
> - Los métodos auxiliares `etiqueta(...)`, `test(...)` y `json(...)` preparan datos y cuerpos de petición.
>
> **Qué comprueba**
>
> | Grupo          | Qué verifica                                                                                                                                                                                                                 |
> | -------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
> | Seguridad      | Sin autenticar da 401. Un USER recibe 403 al crear, editar o borrar.                                                                                                                                                         |
> | Alta           | El ADMIN crea un test con etiquetas y recibe 201 con `Location`. Un nombre demasiado corto da 400 con Problem Details. Una etiqueta inexistente da 404.                                                                      |
> | Edición        | Cambiar el nombre sustituye las etiquetas. Un test inexistente da 404.                                                                                                                                                       |
> | Borrado lógico | `DELETE` deja `activo=false`, y la fila sigue en la BD. Un USER no ve los tests inactivos, ni en el listado ni en el detalle (404).                                                                                          |
> | Listado        | Filtro por nombre sin distinguir mayúsculas, con `%` y `_` tratados como texto literal. Filtro por etiqueta. Paginación con `page`, `size` y `sort`. El ADMIN puede filtrar por `activo`. El listado incluye `fechaEdicion`. |
> | Estado (T-18)  | Se puede crear un test como borrador. Editar cambia `activo` solo si viene en el cuerpo. `GET /api/tests/estado` cuenta publicados y borradores, y a un USER le da 403.                                                      |
> | Rendimiento    | `elListadoNoGeneraN1` activa las estadísticas de Hibernate, hace el listado con 2 tests y luego con 10, y comprueba que el número de sentencias SQL es el mismo. Así se verifica que no hay N+1.                             |
>
> Hay dos detalles de cómo está escrito. Los tests llevan `@org.junit.jupiter.api.Test` con el nombre completo porque nuestra entidad también se llama `Test` y chocarían los nombres. Y se usa `entityManager.clear()` antes de las peticiones para que Hibernate no reutilice entidades en memoria y las consultas se hagan de verdad.
>
> Son 20 tests y todos pasan.

## Usted

> perfecto pues listo

## Claude

> Perfecto. Un recordatorio: todo T-18 sigue sin commitear en `feature/T-18-gestion-tests`, y el backend y el front van mezclados. Cuando quieras, hago el commit, mejor en dos (API y web), y abro la PR contra `develop`. Aún queda la revisión cruzada de la PR #59, y el AuthGuard de T-12 para cerrar el criterio de rutas protegidas.

## Usted

> haz el commit en dos, api y web

## Claude

> Hechos los dos commits en `feature/T-18-gestion-tests`, y el árbol de trabajo queda limpio:
>
> - `d3b13d9` `feat(tests): añadir estado editable, fecha de edición y recuento por estado (T-18)`. Es la parte de la API.
> - `069d582` `feat(web): añadir gestión de tests con listado, filtros y formulario (T-18)`. Es la parte de la web.
>
> No los he subido a origin ni he abierto la PR. Dime si lo hago y la abro contra `develop`.

## Usted

> sube la rama y abre la PR a develop

## Claude

> La rama está subida y la PR de T-18 está abierta contra `develop`, lista para revisar y sin checks de CI todavía. La PR #59 de T-17 ya aparece fusionada.
>
> https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/60
>
> En la descripción dejé anotado que falta el AuthGuard (T-12), que las rutas llevan `TODO(T-12)` y que la PR cambia `app.config.ts`, donde T-12 también toca. Según las normas del equipo necesita 2 aprobaciones y tú no cuentas como aprobador. Con una PR tuya en revisión, conviene revisar las ajenas antes de empezar T-19.

## Usted

> dame el pront que te debería de haber dado para hacer cada tarjeta

## Claude

> Un prompt por tarjeta no hace falta: el trabajo se repite y la plantilla es la misma. Lo que me faltó fue información que tuve que descubrir o preguntarte sobre la marcha. Esta es la plantilla que habría evitado casi todas las vueltas.
>
> ```text
> Haz la tarjeta T-XX del Kanban.md.
>
> Contexto
> - Rama: sal de `develop` actualizado y crea `feature/T-XX-descripcion`. No borres ramas.
> - Diseño: <enlace(s) de Figma a los frames concretos, o "no aplica">. Si el diseño choca con el
>   modelo de datos o con otra tarjeta, no improvises: dime las diferencias y las opciones con tu
>   recomendación antes de tocar código.
> - Dependencias: <qué tarjetas ya están fusionadas y cuáles no (por ejemplo, T-12 sin hacer: deja
>   TODO(T-12) en vez de inventar el AuthGuard)>.
> - Alcance: solo lo que pide la tarjeta. Lo que dependa de otras personas o tarjetas, déjalo fuera y
>   anótalo.
>
> Cómo trabajar
> - Sigue los patrones del código existente (por ejemplo, la página de etiquetas o `EtiquetaController`)
>   y las reglas de ENTIDADES.md (RN-xx) y AGENTS.md.
> - Cumple todos los criterios de aceptación de la tarjeta. Al terminar, dime uno por uno cuáles se
>   cumplen y cuáles no, y con qué prueba lo has comprobado.
> - Escribe tests y ejecútalos: `./mvnw test` en la API, `ng test` y `ng build` en la web. Si algo
>   falla y ya fallaba en `develop`, dímelo aparte, no lo mezcles con mi tarjeta.
> - Si hay interfaz, ábrela en el navegador con datos de prueba y compárala con Figma. Quita
>   después cualquier mock o cambio temporal.
>
> Entrega
> - Commits convencionales (`feat(api): ... (T-XX)`), uno por capa si toca api y web.
> - Termina con la PR contra `develop` (nunca contra `main`), con qué cambia, decisiones tomadas
>   y qué debe mirar el revisor. No hagas commit ni PR hasta que yo lo diga.
> ```
>
> **Qué me faltó en esta sesión y cuándo lo supe**
>
> - **Figma:** la primera versión de T-18 la hice sin diseño y la rehíce después.
> - **Rama base:** el comando de crear la PR decía `main` y las normas del equipo dicen `develop`.
> - **Estado de T-12:** el criterio del AuthGuard no se puede cumplir todavía y se cerró con un `TODO`.
> - **`develop` roto:** no compilaba por los imports de CORS y había tests fallando. Lo supe al ejecutar.
> - **Decisiones de producto:** el significado de "Borrador" y si ampliar la API los pregunté yo a mitad de camino.
>
> Si me das el campo "Diseño" y el de "Dependencias" rellenos al empezar, el resto lo resuelvo sin preguntar.
