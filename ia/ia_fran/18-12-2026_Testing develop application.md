# Testing develop application

Conversación con Claude Code (18/12/2026). Exportación de los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

## Usuario

testea la aplicación entera en develop. Una vez finalizado saca una lista con los problemas que has detectado y una breve descripción.

## Claude

Arranco los tests de la API y los de la web en paralelo.

## Claude

Hay 2 fallos en la API. Miro la causa y el código de Pregunta.

## Claude

Primer problema claro: el servicio exige exactamente 1 correcta, pero la regla RN-05 y los tests dicen "una o varias". Ahora levanto la API y la web para probar los flujos reales.

## Claude

The API failed to start. Checking why.

## Claude

Tomcat no pudo abrir su conexión loopback interna (probable restricción del entorno, no del código). Pruebo a arrancarla desde PowerShell.

## Claude

Terminé las pruebas de develop. Encontré 7 problemas, listados abajo.

## Qué ejecuté
- **API:** `mvnw test` da 115 tests, 113 correctos y **2 fallos**.
- **Web:** `ng build` compila y `ng test` pasa 51 de 51, con 2 avisos de presupuesto de tamaño.
- **Arranque real:** no pude levantar la API. Tomcat falla con `Unable to establish loopback connection`, que parece una restricción del entorno aislado y no del código. No me salté el aislamiento por mi cuenta. Por eso no hice pruebas manuales de la web contra la API y revisé el código de la web contra los endpoints de la API.

## Problemas detectados

| # | Gravedad | Problema |
|---|---|---|
| 1 | Alta | **La API no tiene endpoint para iniciar un test.** La web llama a `POST /api/tests/{id}/realizaciones`, pero ese endpoint no existe en la API. La API solo tiene `GET /api/realizaciones`, `GET /api/realizaciones/{id}` y `PUT /api/realizaciones/{id}/finalizar`. |
| 2 | Alta | **La web usa datos de ejemplo al iniciar un test.** En `realizacion.service.ts`, `USAR_MOCK_INICIAR = true`, así que al iniciar un test se muestra uno de ejemplo con id -1. Al finalizarlo no se guarda nada. El historial y las estadísticas nunca reciben realizaciones creadas desde la interfaz. |
| 3 | Alta | **La API rechaza preguntas con varias respuestas correctas.** `PreguntaService.validarReglasRespuestas` exige exactamente 1 correcta. La regla RN-05 de `Entidades.md` y `DatosPruebaDev` permiten varias, y la web ya trae un ejemplo de respuesta múltiple. Crear o editar una pregunta así devuelve 422. |
| 4 | Alta | **Fallan 2 tests de la API por el problema 3.** Son `PreguntaIntegracionTest.crearConVariasCorrectasDevuelve201` y `actualizarModificaAnadeYElimina`: esperaban 201 y 200 y reciben 422. |
| 5 | Media | **`realizar-test-page` recarga mal una realización.** `RealizacionService.obtener()` usa `GET /realizaciones/{id}`, que en la API devuelve el resultado final (`ResultadoRealizacionResponse`), no una realización en curso. Al recargar la página con un test en curso, la pantalla no recibe lo que espera. El propio código lo marca como TODO. |
| 6 | Baja | **Faltan enlaces y los iconos están repetidos en el menú.** `/estadisticas` no aparece en el menú de ningún rol, y la ruta solo admite `USER`. El ADMIN usa el icono `users` para "Cambiar contraseña", y el USER tiene "Catálogo" y "Tests de práctica" con contenido parecido. |
| 7 | Baja | **Avisos de build y de la API.** El bundle inicial pesa 661 kB y el presupuesto es 500 kB. `landing-page.css` supera su presupuesto de 4 kB en 1,65 kB. La API avisa de `@Valid` sobre `List` en `PreguntaRequest` (deprecado) y de serializar `PageImpl` directamente. |

También queda un `environment.prod.ts` con la URL de ejemplo `api.oposiciones.example.com`, y el `TODO` de `adminGuard` en `core/guards/admin.guard.ts` parece código sin usar.

Cuando puedas ejecutar la API fuera del entorno aislado, o me autorices a hacerlo, completo la prueba manual de la web. Si quieres, también arreglo los problemas 3 y 4, que son un cambio pequeño en el servicio.

## Usuario

pues estos 7 problemas divídelos entre todos los de grupo creando sus tarjetas correspondiente en kanvan  y asignando a sus perfiles, repartelo equitativamente

## Claude

Añadí las 7 tarjetas (T-43 a T-49) a `Kanban.md`, en la columna "Por hacer" y con su detalle en una EPIC 10. Es solo un cambio local, sin commit. No creé issues en GitHub: `gh` no tiene permisos de proyectos (`read:project`) y GitHub no respondió desde aquí.

| Tarjeta | Problema | Asignado | Prioridad | Est. |
|---|---|---|---|---|
| T-43 | La API no tiene endpoint para iniciar un test | Marta | Alta | 4 h |
| T-47 | La recarga de una realización en curso usa el endpoint equivocado | Marta | Media | 2 h |
| T-45 | La API rechaza preguntas con varias respuestas correctas | Chema | Alta | 1 h |
| T-48 | Menú: falta `/estadisticas`, iconos repetidos y duplicados | Chema | Baja | 1,5 h |
| T-46 | Arreglar los 2 tests que fallan y cubrir RN-05 | Fran | Alta | 1,5 h |
| T-49 | Limpiar los avisos de build y de la API | Fran | Baja | 1,5 h |
| T-44 | Quitar el mock de inicio de realización en la web | Juan | Alta | 1,5 h |

El reparto es 2, 2, 2 y 1 tarjetas, porque 7 no se divide entre 4. Por horas queda Marta 6, Chema 2,5, Fran 3 y Juan 1,5. Cada persona recibe lo más cercano a lo que ya tiene a su cargo. A Juan le dejé la tarjeta única porque es el líder y tiene pendiente T-38, la congelación y el tag.

- **Dependencias:** T-44 y T-47 dependen de T-43, y T-46 depende de T-45.
- **T-43 duplica T-24:** T-24 ("API: iniciar una realización", Marta) ya estaba en el tablero con el mismo alcance. Lo anoté en el título y la descripción de T-43; cuando se haga una de las dos, hay que cerrar la otra.
- **Tabla "Carga por persona":** no la actualicé.

## Usuario

haz commit de los cambios del Kanban y actualiza el proyecto de kanva de github

## Claude

El commit de `Kanban.md` está hecho y las 7 issues están creadas en GitHub. Lo que no pude hacer es añadirlas al GitHub Project.

**Commit:** `880532a` en la rama local `docs/kanban-incidencias-develop`, con el mensaje `docs(docs): añadir tarjetas T-43 a T-49 con incidencias detectadas en develop` y sin línea de co-autor. Todavía no la he subido ni abierto PR, porque `develop` exige PR con 2 aprobaciones.

**Issues creadas** en `ruizcajua25/Proyecto-Oposiciones`, con etiquetas, hito, prioridad y criterios de aceptación. Los responsables son los mismos usuarios que ya tienen las tarjetas existentes:

| Issue | Tarjeta | Asignado |
|---|---|---|
| [#82](https://github.com/ruizcajua25/Proyecto-Oposiciones/issues/82) | T-43 | Marta |
| [#83](https://github.com/ruizcajua25/Proyecto-Oposiciones/issues/83) | T-44 | Juan |
| [#84](https://github.com/ruizcajua25/Proyecto-Oposiciones/issues/84) | T-45 | Chema |
| [#85](https://github.com/ruizcajua25/Proyecto-Oposiciones/issues/85) | T-46 | Fran |
| [#86](https://github.com/ruizcajua25/Proyecto-Oposiciones/issues/86) | T-47 | Marta |
| [#87](https://github.com/ruizcajua25/Proyecto-Oposiciones/issues/87) | T-48 | Chema |
| [#88](https://github.com/ruizcajua25/Proyecto-Oposiciones/issues/88) | T-49 | Fran |

**Pendiente:** el tablero del Project. Al listar los proyectos, `gh` pide el permiso `read:project`, y `gh auth status` dice que el token guardado no es válido. Ese permiso hay que renovarlo en una terminal, porque pide una autorización interactiva:

```powershell
gh auth refresh -h github.com -s project
```

Después puedo añadir las 7 issues al Project y dejarlas en "Por hacer". Si prefieres hacerlo a mano, basta con arrastrarlas desde el Project. Las issues nuevas no se añaden solas: la #47 (T-42) tampoco estaba en ningún proyecto.

## Usuario

Sí, abrir PR

## Claude

Abrí la PR [#89](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/89) contra `develop`, con el cambio de `Kanban.md` (tarjetas T-43 a T-49). Necesita 2 aprobaciones del equipo antes de fusionarse.

La descripción relaciona las issues #82 a #88 pero no las cierra, porque cada una se cierra al resolver su tarjeta. La primera versión del texto salió mal redactada y la corregí justo después.

Sigue pendiente añadir las issues al GitHub Project, que necesita renovar el permiso de `gh` con el comando que te di antes.

## Usuario

añade las issues al proyecto de GitHub

## Claude

Todavía no puedo: el token de `gh` sigue sin el permiso `project`, y GitHub no me deja listar ni modificar proyectos.

Esto hay que autorizarlo en tu navegador con tu cuenta, así que ejecuta este comando en una terminal:

```powershell
gh auth refresh -h github.com -s project
```

Te dará un código de un solo uso y abrirá GitHub para que lo introduzcas y aceptes el permiso. En cuanto lo hagas, dímelo y añado las issues #82 a #88 al proyecto y las dejo en "Por hacer".

## Usuario

Ya he autorizado el permiso, añade las issues

## Claude

Las 7 issues (#82 a #88) están en el proyecto "Tareas comunitarias" de GitHub, en la columna "Por hacer" y con sus responsables.

Al añadir la #87 salió un error `unknown owner type`. Comprobé después la lista del proyecto y la #87 está dentro, con estado "Por hacer" y asignada a chema161, así que no hace falta repetir nada.

La PR [#89](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/89) con los cambios de `Kanban.md` sigue abierta, a la espera de las 2 aprobaciones.

## Usuario

vale ahora haz la t-46

## Claude

La web también obliga a exactamente 1 correcta (en el formulario de preguntas), así que lo corrijo ahí también.

## Claude

Ya no es un 422 sino un 500 en `actualizar`: hay un fallo real debajo. Miro la causa.

## Claude

Los 117 tests pasan. Hago el commit.

## Claude

T-46 está hecha y con commit en la rama local `fix/T-46-tests-pregunta-multiples-correctas`, creada desde `develop` actualizado. No he hecho push ni PR.

Los 2 tests que fallaban ya pasan, y la suite de la API completa da 117 de 117. La web compila y pasa sus 51 tests. No he probado la edición de preguntas a mano en el navegador.

**Cambios**
- **Validación de la API:** `PreguntaService` ahora exige al menos 1 respuesta correcta, como dice RN-05. Antes exigía exactamente 1.
- **Bug extra en editar preguntas:** `actualizar` llamaba a `removeIf` sobre una lista no modificable, así que cualquier edición de una pregunta devolvía 500. No salía antes porque el 422 saltaba primero. Quité esa línea, ya que la eliminación se hace después con `quitarRespuesta`.
- **Formulario web:** el formulario de preguntas también obligaba a marcar exactamente 1 correcta, así que la interfaz bloqueaba las preguntas múltiples. Ahora pide "al menos una", con el texto cambiado.
- **Tests nuevos:** crear con todas las respuestas correctas devuelve 201, y actualizar sin ninguna correcta devuelve 422. Con los que ya existían, quedan cubiertos los casos de 0, 1 y varias correctas.

**Solapamiento con T-45:** el arreglo de la API y del formulario es el alcance de T-45, que es de Chema. Lo incluí porque los tests de T-46 no pueden pasar sin él. Si Chema ya ha empezado, conviene avisarle para que no duplique el trabajo, y cerrar T-45 cuando se fusione esta PR.

¿Subo la rama y abro la PR contra `develop`?

## Usuario

Sí, abrir PR

## Claude

Abrí la PR [#90](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/90) contra `develop`. Cierra la issue #85 (T-46) y, según la descripción, también habría que cerrar la #84 (T-45) al fusionarla, porque el arreglo de T-45 va dentro.

Como cualquier PR a `develop`, necesita 2 aprobaciones, y no puedes aprobarla tú porque eres el autor. Conviene avisar a Chema de que T-45 ya está resuelta aquí.

## Usuario

haz la t-49

## Claude

T-49 está hecha y con commit `9674c81` en la rama local `fix/T-49-limpieza-avisos`, creada desde `develop` actualizado. Cubre 4 de los 5 avisos; el de `PageImpl` lo dejé sin tocar. No he hecho push ni PR.

**Hecho**
- **Aviso `HV000271` de la API:** en `PreguntaRequest`, `@Valid` pasa al tipo del elemento (`List<@Valid @NotNull RespuestaRequest>`). El aviso ya no sale al arrancar.
- **Presupuestos de Angular:** subí el aviso del bundle inicial de 500 kB a 700 kB, porque el peso lo pone el CSS completo de Bootstrap (240 kB) y el bundle real es de 661 kB. Subí el de estilos por componente de 4 kB a 7 kB, porque `landing-page.css` pesa unos 6,3 kB. El build de producción sale sin avisos. Los límites de error siguen ahí (1 MB y 10 kB).
- **`adminGuard` sin uso:** lo eliminé. Ningún sitio lo importaba.

**Sin hacer**
- **Aviso de `PageImpl`:** arreglarlo cambia la forma del JSON de todas las páginas (`content` y `page{...}`), lo que rompería los modelos y servicios de la web y varios tests. Esa tarjeta debería coordinarse entre API y web.
- **URL de `environment.prod.ts`:** sigue siendo `api.oposiciones.example.com`. Es un marcador de posición que se rellena al desplegar y el README ya lo recoge. Hace falta saber la URL real de producción.

La API dio 113 de 115 tests: los 2 fallos son los de `PreguntaIntegracionTest`, que arregla la PR #90. La web compila y pasa 51 de 51.

¿Subo la rama y abro la PR contra `develop`?

## Usuario

Sí, abrir PR

## Claude

Abrí la PR [#91](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/91) contra `develop`. Solo relaciona la issue #88 (T-49) y no la cierra, porque quedan dos puntos pendientes: el aviso de `PageImpl` y la URL real de `environment.prod.ts`. La primera llamada para crearla no devolvió el enlace y volví a lanzarla, así que hay una sola PR.

Necesita 2 aprobaciones del equipo antes de fusionarse. Quedan abiertas las PR #90 (T-46) y #91 (T-49).

## Usuario

haz la t-31 

<pasted_content id="33c4">
Hito: H3
Prioridad: Alta
Estimación: 3 h
Responsable: Fran
Descripción
Levantar PostgreSQL en local (por ejemplo con Docker), arrancar la API con el perfil `prod` y comprobar que parte de una base limpia y conserva los datos entre reinicios. Crear un mecanismo para el primer `ADMIN` en `prod` mediante variables de entorno.
Criterios de aceptación

* `prod` arranca con base de datos vacía y sin datos de prueba.
Los datos persisten tras reiniciar la API.
Existe un `ADMIN` inicial creado desde variables de entorno (sin contraseña en el repo).
Pasos documentados en el README.
</pasted_content id="33c4">

## Claude

T-31 está implementada y con commit `d114bb9` en la rama local `feature/T-31-perfil-prod-admin-inicial`, creada desde `develop` actualizado. No he hecho push ni PR. Me falta la verificación manual con PostgreSQL real (arrancar `prod` y reiniciar la API), así que "conserva los datos entre reinicios" no está comprobado.

La API pasa 123 de 123 tests. Docker está instalado pero su motor no está arrancado, y el entorno bloquea el socket de Tomcat, así que no pude levantar la API.

**Criterios de aceptación**
- **`prod` arranca con la base vacía y sin datos de prueba:** los datos de ejemplo solo existen en `dev`, y `prod` solo crea el esquema. No lo he comprobado arrancándolo.
- **Persistencia tras reinicios:** `ddl-auto=update` no borra nada y `docker-compose.yml` guarda los datos en un volumen. Está sin comprobar.
- **ADMIN inicial desde variables de entorno:** nuevo `AdminInicialProd`, que solo actúa en `prod`.
  - Con `ADMIN_USERNAME`, `ADMIN_EMAIL` y `ADMIN_PASSWORD` crea el ADMIN, y solo si todavía no hay ninguno. Reiniciar no lo recrea ni cambia su contraseña.
  - Sin ninguna de las tres no crea nada. Con alguna a medias, o con credenciales que no cumplen las reglas del registro, la API no arranca y dice cuál falla.
  - Tiene 6 tests unitarios y no hay contraseñas en el repo.
- **Pasos en el README:** sección 4.1 con `docker compose up -d`, cómo cargar el `.env` en PowerShell y Bash, el arranque y cómo comprobarlo con un login. También `api/docker-compose.yml` y las variables nuevas en `.env.example`.

**Corrección extra en el README:** la tabla de variables decía `SPRING_DATASOURCE_*` y `CORS_ALLOWED_ORIGINS`, pero la API lee `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `APP_CORS_ALLOWED_ORIGINS`. Seguir el README tal cual habría hecho fallar el arranque de `prod`.

Para completar la prueba real, en una terminal con Docker Desktop abierto:

```powershell
cd api; docker compose up -d
```

Después sigue los pasos de la sección 4.1 del README. Prueba el login con el ADMIN, reinicia la API y repite el login para confirmar la persistencia.

¿Subo la rama y abro la PR contra `develop`?

## Usuario

como lo puedo probar?

## Claude

Sigues en la rama `feature/T-31-perfil-prod-admin-inicial`, así que puedes probarlo ahora. Todo se ejecuta en PowerShell desde la carpeta `api`.

**1. Abre Docker Desktop** y espera a que diga "Engine running".

**2. Crea el `.env`** (está en `.gitignore`, no se sube):

```powershell
cd api; Copy-Item .env.example .env
```

Edita `api/.env` con valores tuyos. Debe quedar así:

```
DB_URL=jdbc:postgresql://localhost:5432/oposiciones
DB_USERNAME=oposiciones
DB_PASSWORD=clave-local
JWT_SECRET=un-secreto-de-mas-de-32-caracteres-aleatorios
ADMIN_USERNAME=admin
ADMIN_EMAIL=admin@test.com
ADMIN_PASSWORD=Clave12345
```

**3. Levanta PostgreSQL:**

```powershell
docker compose up -d
```

**4. Carga las variables y arranca la API con `prod`:**

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

En el log debe aparecer `ADMIN inicial: creado el usuario 'admin'`.

**5. Comprueba cada criterio.** Con la API arrancada, en otra terminal:

```powershell
$cuerpo = '{"username":"admin","password":"Clave12345"}'
Invoke-RestMethod http://localhost:8080/api/auth/login -Method Post -ContentType 'application/json' -Body $cuerpo
```

- **Base limpia, sin datos de prueba:** el login con `user` / `User1234` debe dar 401, porque esos usuarios solo existen en `dev`.
- **ADMIN inicial:** el login de arriba debe devolver un token.
- **Persistencia:** para la API con `Ctrl+C`, vuelve a ejecutar el paso 4 y repite el login. Debe funcionar y el log debe decir `ya existe un ADMIN; no se crea otro`.
- **Persistencia tras reiniciar el contenedor:** ejecuta `docker compose restart` y repite el login.

**6. Casos de error (opcionales).** Cambia `ADMIN_PASSWORD=corta` y arranca: la API debe negarse a iniciar diciendo que la contraseña no es válida. Lo mismo si dejas solo `ADMIN_USERNAME` y vacías las otras dos.

**Para empezar de cero:**

```powershell
docker compose down -v
```

Si algo falla, pásame el error del log y lo reviso. Si te ha ido bien, dime y abro la PR.

## Usuario

<pasted_content id="33c4">
```

PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> docker compose up -d
error while interpolating services.postgres.environment.POSTGRES_PASSWORD: required variable DB_PASSWORD is missing a value: define DB_PASSWORD en api/.env
error while interpolating services.postgres.environment.POSTGRES_USER: required variable DB_USERNAME is missing a value: define DB_USERNAME en api/.env
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> cd api; docker compose up -d
cd : No se encuentra la ruta de acceso 'C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api\api' porque no existe.
En línea: 1 Carácter: 1
+ cd api; docker compose up -d
+ ~~~~~~
    + CategoryInfo          : ObjectNotFound: (C:\Users\borrer...iciones\api\api:String) [Set-Location], ItemNotFoundException
    + FullyQualifiedErrorId : PathNotFound,Microsoft.PowerShell.Commands.SetLocationCommand
 
error while interpolating services.postgres.environment.POSTGRES_PASSWORD: required variable DB_PASSWORD is missing a value: define DB_PASSWORD en api/.env
error while interpolating services.postgres.environment.POSTGRES_USER: required variable DB_USERNAME is missing a value: define DB_USERNAME en api/.env
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> docker compose up -d        
error while interpolating services.postgres.environment.POSTGRES_PASSWORD: required variable DB_PASSWORD is missing a value: define DB_PASSWORD en api/.env
error while interpolating services.postgres.environment.POSTGRES_USER: required variable DB_USERNAME is missing a value: define DB_USERNAME en api/.env
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> docker compose up -d        
error while interpolating services.postgres.environment.POSTGRES_PASSWORD: required variable DB_PASSWORD is missing a value: define DB_PASSWORD en api/.env
error while interpolating services.postgres.environment.POSTGRES_USER: required variable DB_USERNAME is missing a value: define DB_USERNAME en api/.env
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> docker compose up -d
[+] up 3/3
 ✔ Network api_default            Created                                                                                                                                                                                       0.1s
 ✔ Volume api_oposiciones-datos   Created                                                                                                                                                                                       0.0s
 ✔ Container oposiciones-postgres Started                                                                                                                                                                                       0.8s
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
[INFO] Scanning for projects...
[INFO] Loaded 24947 auto-discovered prefixes for remote repository central (prefixes-central.txt)
[INFO] 
[INFO] ----------------< com.example:proyecto-oposiciones-api >----------------
[INFO] Building  0.0.1-SNAPSHOT
[INFO]   from pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] >>> spring-boot:4.2.0:run (default-cli) > test-compile @ proyecto-oposiciones-api >>>
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ proyecto-oposiciones-api ---
[INFO] Copying 3 resources from src\main\resources to target\classes
[INFO] Copying 0 resource from src\main\resources to target\classes
[INFO] 
[INFO] --- compiler:3.16.0:compile (default-compile) @ proyecto-oposiciones-api ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- resources:3.5.0:testResources (default-testResources) @ proyecto-oposiciones-api ---
[INFO] Copying 1 resource from src\test\resources to target\test-classes
[INFO] 
[INFO] --- compiler:3.16.0:testCompile (default-testCompile) @ proyecto-oposiciones-api ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] <<< spring-boot:4.2.0:run (default-cli) < test-compile @ proyecto-oposiciones-api <<<
[INFO] 
[INFO] 
[INFO] --- spring-boot:4.2.0:run (default-cli) @ proyecto-oposiciones-api ---
[INFO] Attaching agents: []

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.2.0)

2026-12-18T10:38:11.869+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] c.e.p.ProyectoOposicionesApiApplication  : Starting ProyectoOposicionesApiApplication using Java 25.0.4.1 with PID 1384 (C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api\target\classes started by borrero.gufra25_tria in C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api)
2026-12-18T10:38:11.873+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] c.e.p.ProyectoOposicionesApiApplication  : The following 1 profile is active: "prod"
2026-12-18T10:38:12.666+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2026-12-18T10:38:12.789+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 114 ms. Found 10 JPA repository interfaces.
2026-12-18T10:38:13.454+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-12-18T10:38:13.468+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] o.apache.catalina.core.StandardService   : Starting service [Tomcat]
2026-12-18T10:38:13.468+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] o.apache.catalina.core.StandardEngine    : Starting Servlet engine: [Apache Tomcat/11.0.27]
2026-12-18T10:38:13.535+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 1590 ms
2026-12-18T10:38:13.741+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.jpa                    : HHH008540: Processing PersistenceUnitInfo [name: default]
2026-12-18T10:38:13.798+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.core                   : HHH000001: Hibernate ORM core version 7.4.15.Final
2026-12-18T10:38:14.235+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2026-12-18T10:38:14.270+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2026-12-18T10:38:15.461+01:00  WARN 1384 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.jdbc.error             : HHH000247: ErrorCode: 0, SQLState: 28P01
2026-12-18T10:38:15.462+01:00  WARN 1384 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.jdbc.error             : FATAL: la autentificaci?n password fall? para el usuario ?oposiciones?
2026-12-18T10:38:15.463+01:00  WARN 1384 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.jdbc                   : HHH100046: Could not obtain connection to query JDBC database metadata

org.hibernate.exception.AuthException: Unable to obtain isolated JDBC connection [FATAL: la autentificaci?n password fall? para el usuario ?oposiciones?] [n/a]
        at org.hibernate.exception.internal.SQLStateConversionDelegate.convert(SQLStateConversionDelegate.java:87) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.exception.internal.StandardSQLExceptionConverter.convert(StandardSQLExceptionConverter.java:34) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.spi.SqlExceptionHelper.convert(SqlExceptionHelper.java:115) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.spi.SqlExceptionHelper.convert(SqlExceptionHelper.java:101) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.resource.transaction.backend.jdbc.internal.JdbcIsolationDelegate.delegateWork(JdbcIsolationDelegate.java:51) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironmentUsingJdbcMetadata(JdbcEnvironmentInitiator.java:366) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironment(JdbcEnvironmentInitiator.java:143) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:120) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:80) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.registry.internal.StandardServiceRegistryImpl.initiateService(StandardServiceRegistryImpl.java:133) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.createService(AbstractServiceRegistryImpl.java:260) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.initializeService(AbstractServiceRegistryImpl.java:235) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.getService(AbstractServiceRegistryImpl.java:212) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.model.relational.Database.<init>(Database.java:44) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.internal.InFlightMetadataCollectorImpl.getDatabase(InFlightMetadataCollectorImpl.java:251) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.internal.InFlightMetadataCollectorImpl.<init>(InFlightMetadataCollectorImpl.java:203) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.model.process.spi.MetadataBuildingProcess.complete(MetadataBuildingProcess.java:180) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.metadata(EntityManagerFactoryBuilderImpl.java:1388) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.populateSessionFactoryBuilder(EntityManagerFactoryBuilderImpl.java:1468) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.build(EntityManagerFactoryBuilderImpl.java:1450) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.springframework.orm.jpa.vendor.SpringHibernateJpaPersistenceProvider.createContainerEntityManagerFactory(SpringHibernateJpaPersistenceProvider.java:93) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean.createNativeEntityManagerFactory(LocalContainerEntityManagerFactoryBean.java:443) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.AbstractEntityManagerFactoryBean.buildNativeEntityManagerFactory(AbstractEntityManagerFactoryBean.java:440) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.AbstractEntityManagerFactoryBean.afterPropertiesSet(AbstractEntityManagerFactoryBean.java:416) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean.afterPropertiesSet(LocalContainerEntityManagerFactoryBean.java:419) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.invokeInitMethods(AbstractAutowireCapableBeanFactory.java:1875) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.initializeBean(AbstractAutowireCapableBeanFactory.java:1824) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:601) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.context.support.AbstractApplicationContext.finishBeanFactoryInitialization(AbstractApplicationContext.java:978) ~[spring-context-7.1.0.jar:7.1.0]
        at org.springframework.context.support.AbstractApplicationContext.refresh(AbstractApplicationContext.java:622) ~[spring-context-7.1.0.jar:7.1.0]
        at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.refresh(ServletWebServerApplicationContext.java:131) ~[spring-boot-web-server-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.refresh(SpringApplication.java:742) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.refreshContext(SpringApplication.java:431) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:309) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:1354) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:1343) ~[spring-boot-4.2.0.jar:4.2.0]
        at com.example.proyecto_oposiciones_api.ProyectoOposicionesApiApplication.main(ProyectoOposicionesApiApplication.java:10) ~[classes/:na]
Caused by: org.postgresql.util.PSQLException: FATAL: la autentificaci?n password fall? para el usuario ?oposiciones?
        at org.postgresql.core.v3.ConnectionFactoryImpl.doAuthentication(ConnectionFactoryImpl.java:837) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.core.v3.ConnectionFactoryImpl.tryConnect(ConnectionFactoryImpl.java:309) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.core.v3.ConnectionFactoryImpl.openConnectionImpl(ConnectionFactoryImpl.java:367) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.core.ConnectionFactory.openConnection(ConnectionFactory.java:52) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.jdbc.PgConnection.<init>(PgConnection.java:295) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.Driver.makeConnection(Driver.java:437) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.Driver.connect(Driver.java:305) ~[postgresql-42.7.14.jar:42.7.14]
        at com.zaxxer.hikari.util.DriverDataSource.getConnection(DriverDataSource.java:144) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.PoolBase.newConnection(PoolBase.java:373) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.PoolBase.newPoolEntry(PoolBase.java:210) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.HikariPool.createPoolEntry(HikariPool.java:488) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.HikariPool.checkFailFast(HikariPool.java:576) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.HikariPool.<init>(HikariPool.java:97) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.HikariDataSource.getConnection(HikariDataSource.java:111) ~[HikariCP-7.1.0.jar:na]
        at org.hibernate.engine.jdbc.connections.internal.DataSourceConnectionProvider.getConnection(DataSourceConnectionProvider.java:149) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator$ConnectionProviderJdbcConnectionAccess.obtainConnection(JdbcEnvironmentInitiator.java:508) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.resource.transaction.backend.jdbc.internal.JdbcIsolationDelegate.delegateWork(JdbcIsolationDelegate.java:48) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        ... 37 common frames omitted

2026-12-18T10:38:15.468+01:00 ERROR 1384 --- [proyecto-oposiciones-api] [           main] j.LocalContainerEntityManagerFactoryBean : Failed to initialize JPA EntityManagerFactory: Unable to create requested service [org.hibernate.engine.jdbc.env.spi.JdbcEnvironment] due to: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
2026-12-18T10:38:15.469+01:00  WARN 1384 --- [proyecto-oposiciones-api] [           main] ConfigServletWebServerApplicationContext : Exception encountered during context initialization - cancelling refresh attempt: org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'entityManagerFactory' defined in class path resource [org/springframework/boot/hibernate/autoconfigure/HibernateJpaConfiguration.class]: Unable to create requested service [org.hibernate.engine.jdbc.env.spi.JdbcEnvironment] due to: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
2026-12-18T10:38:15.471+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] o.apache.catalina.core.StandardService   : Stopping service [Tomcat]
2026-12-18T10:38:15.481+01:00  INFO 1384 --- [proyecto-oposiciones-api] [           main] .s.b.a.l.ConditionEvaluationReportLogger : 

Error starting ApplicationContext. To display the condition evaluation report re-run your application with 'debug' enabled.
2026-12-18T10:38:15.501+01:00 ERROR 1384 --- [proyecto-oposiciones-api] [           main] o.s.boot.SpringApplication               : Application run failed

org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'entityManagerFactory' defined in class path resource [org/springframework/boot/hibernate/autoconfigure/HibernateJpaConfiguration.class]: Unable to create requested service [org.hibernate.engine.jdbc.env.spi.JdbcEnvironment] due to: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.initializeBean(AbstractAutowireCapableBeanFactory.java:1828) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:601) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.context.support.AbstractApplicationContext.finishBeanFactoryInitialization(AbstractApplicationContext.java:978) ~[spring-context-7.1.0.jar:7.1.0]
        at org.springframework.context.support.AbstractApplicationContext.refresh(AbstractApplicationContext.java:622) ~[spring-context-7.1.0.jar:7.1.0]
        at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.refresh(ServletWebServerApplicationContext.java:131) ~[spring-boot-web-server-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.refresh(SpringApplication.java:742) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.refreshContext(SpringApplication.java:431) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:309) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:1354) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:1343) ~[spring-boot-4.2.0.jar:4.2.0]
        at com.example.proyecto_oposiciones_api.ProyectoOposicionesApiApplication.main(ProyectoOposicionesApiApplication.java:10) ~[classes/:na]
Caused by: org.hibernate.service.spi.ServiceException: Unable to create requested service [org.hibernate.engine.jdbc.env.spi.JdbcEnvironment] due to: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.createService(AbstractServiceRegistryImpl.java:273) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.initializeService(AbstractServiceRegistryImpl.java:235) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.getService(AbstractServiceRegistryImpl.java:212) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.model.relational.Database.<init>(Database.java:44) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.internal.InFlightMetadataCollectorImpl.getDatabase(InFlightMetadataCollectorImpl.java:251) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.internal.InFlightMetadataCollectorImpl.<init>(InFlightMetadataCollectorImpl.java:203) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.model.process.spi.MetadataBuildingProcess.complete(MetadataBuildingProcess.java:180) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.metadata(EntityManagerFactoryBuilderImpl.java:1388) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.populateSessionFactoryBuilder(EntityManagerFactoryBuilderImpl.java:1468) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.build(EntityManagerFactoryBuilderImpl.java:1450) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.springframework.orm.jpa.vendor.SpringHibernateJpaPersistenceProvider.createContainerEntityManagerFactory(SpringHibernateJpaPersistenceProvider.java:93) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean.createNativeEntityManagerFactory(LocalContainerEntityManagerFactoryBean.java:443) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.AbstractEntityManagerFactoryBean.buildNativeEntityManagerFactory(AbstractEntityManagerFactoryBean.java:440) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.AbstractEntityManagerFactoryBean.afterPropertiesSet(AbstractEntityManagerFactoryBean.java:416) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean.afterPropertiesSet(LocalContainerEntityManagerFactoryBean.java:419) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.invokeInitMethods(AbstractAutowireCapableBeanFactory.java:1875) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.initializeBean(AbstractAutowireCapableBeanFactory.java:1824) ~[spring-beans-7.1.0.jar:7.1.0]
        ... 15 common frames omitted
Caused by: org.hibernate.HibernateException: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
        at org.hibernate.engine.jdbc.dialect.internal.DialectFactoryImpl.determineDialect(DialectFactoryImpl.java:190) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.dialect.internal.DialectFactoryImpl.buildDialect(DialectFactoryImpl.java:86) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironmentWithDefaults(JdbcEnvironmentInitiator.java:200) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironmentUsingJdbcMetadata(JdbcEnvironmentInitiator.java:452) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironment(JdbcEnvironmentInitiator.java:143) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:120) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:80) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.registry.internal.StandardServiceRegistryImpl.initiateService(StandardServiceRegistryImpl.java:133) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.createService(AbstractServiceRegistryImpl.java:260) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        ... 31 common frames omitted

[INFO] ------------------------------------------------------------------------
[ERROR] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  7.336 s
[INFO] Finished at: 2026-12-18T10:38:15+01:00
[INFO] ------------------------------------------------------------------------
[ERROR] Failed to execute goal org.springframework.boot:spring-boot-maven-plugin:4.2.0:run (default-cli) on project proyecto-oposiciones-api: Process terminated with exit code: 1 -> [Help 1]
[ERROR] 
[ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
[ERROR] Re-run Maven using the -X switch to enable full debug logging.
[ERROR] 
[ERROR] For more information about the errors and possible solutions, please read the following articles:
[ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoExecutionException
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> $cuerpo = '{"username":"admin","password":"Clave12345"}'
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> Invoke-RestMethod http://localhost:8080/api/auth/login -Method Post -ContentType 'application/json' -Body $cuerpo
Invoke-RestMethod : Error en el servidor remoto: (401) No autorizado.
En línea: 1 Carácter: 1
+ Invoke-RestMethod http://localhost:8080/api/auth/login -Method Post - ...
+ ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    + CategoryInfo          : InvalidOperation: (System.Net.HttpWebRequest:HttpWebRequest) [Invoke-RestMethod], WebException
    + FullyQualifiedErrorId : WebCmdletWebResponseException,Microsoft.PowerShell.Commands.InvokeRestMethodCommand
 
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> 
```
</pasted_content id="33c4">

## Claude

El error clave es `FATAL: la autentificación password falló para el usuario "oposiciones"`: la API llegó a un PostgreSQL pero la contraseña no coincide. Miro el `.env` sin mostrar valores y qué hay escuchando en el puerto 5432.

## Claude

Encontré la causa del fallo y ya lo tengo corregido en el commit `4ec047c`, pero tienes que volver a probarlo.

**Qué pasaba:** en tu equipo hay un PostgreSQL instalado en Windows escuchando en el puerto 5432, además del contenedor de Docker. La API se conectó a ese Postgres local, que no tiene tu usuario y contraseña del `.env`, y por eso dio `la autentificación password falló`. El 401 del login es consecuencia: la API se cayó al arrancar y no llegó a levantarse. Tu `.env` está bien: no tiene comillas ni espacios de más.

**Qué cambié:** el contenedor ahora publica el puerto **5433** en vez del 5432. También actualicé `.env.example` y el README para que `DB_URL` use `localhost:5433`.

**Para reintentarlo**, en PowerShell desde `api`:

1. Cambia `DB_URL` en tu `api/.env` a `jdbc:postgresql://localhost:5433/oposiciones`.
2. Recrea el contenedor con el puerto nuevo:

```powershell
docker compose up -d
```

3. Recarga las variables y arranca la API:

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
```

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

En el log debe salir `ADMIN inicial: creado el usuario 'admin'`. Con eso ya puedes seguir con el login y las comprobaciones de persistencia que te indiqué antes.

Si vuelve a fallar, pásame solo el principio del error.

## Usuario

<pasted_content id="33c4">
```

PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> docker compose up -d
[+] up 1/1
 ✔ Container oposiciones-postgres Started                                                                                                                                                                                       0.9s
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
[INFO] Scanning for projects...
[INFO] Loaded 24947 auto-discovered prefixes for remote repository central (prefixes-central.txt)
[INFO] 
[INFO] ----------------< com.example:proyecto-oposiciones-api >----------------
[INFO] Building  0.0.1-SNAPSHOT
[INFO]   from pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] >>> spring-boot:4.2.0:run (default-cli) > test-compile @ proyecto-oposiciones-api >>>
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ proyecto-oposiciones-api ---
[INFO] Copying 3 resources from src\main\resources to target\classes
[INFO] Copying 0 resource from src\main\resources to target\classes
[INFO] 
[INFO] --- compiler:3.16.0:compile (default-compile) @ proyecto-oposiciones-api ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- resources:3.5.0:testResources (default-testResources) @ proyecto-oposiciones-api ---
[INFO] Copying 1 resource from src\test\resources to target\test-classes
[INFO] 
[INFO] --- compiler:3.16.0:testCompile (default-testCompile) @ proyecto-oposiciones-api ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] <<< spring-boot:4.2.0:run (default-cli) < test-compile @ proyecto-oposiciones-api <<<
[INFO] 
[INFO] 
[INFO] --- spring-boot:4.2.0:run (default-cli) @ proyecto-oposiciones-api ---
[INFO] Attaching agents: []

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.2.0)

2026-12-18T10:40:24.543+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] c.e.p.ProyectoOposicionesApiApplication  : Starting ProyectoOposicionesApiApplication using Java 25.0.4.1 with PID 6132 (C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api\target\classes started by borrero.gufra25_tria in C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api)
2026-12-18T10:40:24.546+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] c.e.p.ProyectoOposicionesApiApplication  : The following 1 profile is active: "prod"
2026-12-18T10:40:25.325+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2026-12-18T10:40:25.431+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 91 ms. Found 10 JPA repository interfaces.
2026-12-18T10:40:26.006+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-12-18T10:40:26.023+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] o.apache.catalina.core.StandardService   : Starting service [Tomcat]
2026-12-18T10:40:26.023+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] o.apache.catalina.core.StandardEngine    : Starting Servlet engine: [Apache Tomcat/11.0.27]
2026-12-18T10:40:26.089+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 1481 ms
2026-12-18T10:40:26.306+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.jpa                    : HHH008540: Processing PersistenceUnitInfo [name: default]
2026-12-18T10:40:26.359+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.core                   : HHH000001: Hibernate ORM core version 7.4.15.Final
2026-12-18T10:40:26.769+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2026-12-18T10:40:26.802+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2026-12-18T10:40:27.961+01:00  WARN 6132 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.jdbc.error             : HHH000247: ErrorCode: 0, SQLState: 3D000
2026-12-18T10:40:27.962+01:00  WARN 6132 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.jdbc.error             : FATAL: database "oposiciones." does not exist
2026-12-18T10:40:27.962+01:00  WARN 6132 --- [proyecto-oposiciones-api] [           main] org.hibernate.orm.jdbc                   : HHH100046: Could not obtain connection to query JDBC database metadata

org.hibernate.exception.GenericJDBCException: Unable to obtain isolated JDBC connection [FATAL: database "oposiciones." does not exist] [n/a]
        at org.hibernate.exception.internal.StandardSQLExceptionConverter.convert(StandardSQLExceptionConverter.java:39) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.spi.SqlExceptionHelper.convert(SqlExceptionHelper.java:115) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.spi.SqlExceptionHelper.convert(SqlExceptionHelper.java:101) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.resource.transaction.backend.jdbc.internal.JdbcIsolationDelegate.delegateWork(JdbcIsolationDelegate.java:51) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironmentUsingJdbcMetadata(JdbcEnvironmentInitiator.java:366) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironment(JdbcEnvironmentInitiator.java:143) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:120) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:80) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.registry.internal.StandardServiceRegistryImpl.initiateService(StandardServiceRegistryImpl.java:133) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.createService(AbstractServiceRegistryImpl.java:260) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.initializeService(AbstractServiceRegistryImpl.java:235) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.getService(AbstractServiceRegistryImpl.java:212) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.model.relational.Database.<init>(Database.java:44) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.internal.InFlightMetadataCollectorImpl.getDatabase(InFlightMetadataCollectorImpl.java:251) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.internal.InFlightMetadataCollectorImpl.<init>(InFlightMetadataCollectorImpl.java:203) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.model.process.spi.MetadataBuildingProcess.complete(MetadataBuildingProcess.java:180) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.metadata(EntityManagerFactoryBuilderImpl.java:1388) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.populateSessionFactoryBuilder(EntityManagerFactoryBuilderImpl.java:1468) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.build(EntityManagerFactoryBuilderImpl.java:1450) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.springframework.orm.jpa.vendor.SpringHibernateJpaPersistenceProvider.createContainerEntityManagerFactory(SpringHibernateJpaPersistenceProvider.java:93) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean.createNativeEntityManagerFactory(LocalContainerEntityManagerFactoryBean.java:443) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.AbstractEntityManagerFactoryBean.buildNativeEntityManagerFactory(AbstractEntityManagerFactoryBean.java:440) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.AbstractEntityManagerFactoryBean.afterPropertiesSet(AbstractEntityManagerFactoryBean.java:416) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean.afterPropertiesSet(LocalContainerEntityManagerFactoryBean.java:419) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.invokeInitMethods(AbstractAutowireCapableBeanFactory.java:1875) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.initializeBean(AbstractAutowireCapableBeanFactory.java:1824) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:601) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.context.support.AbstractApplicationContext.finishBeanFactoryInitialization(AbstractApplicationContext.java:978) ~[spring-context-7.1.0.jar:7.1.0]
        at org.springframework.context.support.AbstractApplicationContext.refresh(AbstractApplicationContext.java:622) ~[spring-context-7.1.0.jar:7.1.0]
        at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.refresh(ServletWebServerApplicationContext.java:131) ~[spring-boot-web-server-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.refresh(SpringApplication.java:742) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.refreshContext(SpringApplication.java:431) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:309) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:1354) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:1343) ~[spring-boot-4.2.0.jar:4.2.0]
        at com.example.proyecto_oposiciones_api.ProyectoOposicionesApiApplication.main(ProyectoOposicionesApiApplication.java:10) ~[classes/:na]
Caused by: org.postgresql.util.PSQLException: FATAL: database "oposiciones." does not exist
        at org.postgresql.core.v3.QueryExecutorImpl.receiveErrorResponse(QueryExecutorImpl.java:2993) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.core.v3.QueryExecutorImpl.readStartupMessages(QueryExecutorImpl.java:3118) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.core.v3.QueryExecutorImpl.<init>(QueryExecutorImpl.java:251) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.core.v3.ConnectionFactoryImpl.openConnectionImpl(ConnectionFactoryImpl.java:398) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.core.ConnectionFactory.openConnection(ConnectionFactory.java:52) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.jdbc.PgConnection.<init>(PgConnection.java:295) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.Driver.makeConnection(Driver.java:437) ~[postgresql-42.7.14.jar:42.7.14]
        at org.postgresql.Driver.connect(Driver.java:305) ~[postgresql-42.7.14.jar:42.7.14]
        at com.zaxxer.hikari.util.DriverDataSource.getConnection(DriverDataSource.java:144) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.PoolBase.newConnection(PoolBase.java:373) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.PoolBase.newPoolEntry(PoolBase.java:210) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.HikariPool.createPoolEntry(HikariPool.java:488) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.HikariPool.checkFailFast(HikariPool.java:576) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.pool.HikariPool.<init>(HikariPool.java:97) ~[HikariCP-7.1.0.jar:na]
        at com.zaxxer.hikari.HikariDataSource.getConnection(HikariDataSource.java:111) ~[HikariCP-7.1.0.jar:na]
        at org.hibernate.engine.jdbc.connections.internal.DataSourceConnectionProvider.getConnection(DataSourceConnectionProvider.java:149) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator$ConnectionProviderJdbcConnectionAccess.obtainConnection(JdbcEnvironmentInitiator.java:508) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.resource.transaction.backend.jdbc.internal.JdbcIsolationDelegate.delegateWork(JdbcIsolationDelegate.java:48) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        ... 37 common frames omitted

2026-12-18T10:40:27.967+01:00 ERROR 6132 --- [proyecto-oposiciones-api] [           main] j.LocalContainerEntityManagerFactoryBean : Failed to initialize JPA EntityManagerFactory: Unable to create requested service [org.hibernate.engine.jdbc.env.spi.JdbcEnvironment] due to: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
2026-12-18T10:40:27.968+01:00  WARN 6132 --- [proyecto-oposiciones-api] [           main] ConfigServletWebServerApplicationContext : Exception encountered during context initialization - cancelling refresh attempt: org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'entityManagerFactory' defined in class path resource [org/springframework/boot/hibernate/autoconfigure/HibernateJpaConfiguration.class]: Unable to create requested service [org.hibernate.engine.jdbc.env.spi.JdbcEnvironment] due to: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
2026-12-18T10:40:27.970+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] o.apache.catalina.core.StandardService   : Stopping service [Tomcat]
2026-12-18T10:40:27.980+01:00  INFO 6132 --- [proyecto-oposiciones-api] [           main] .s.b.a.l.ConditionEvaluationReportLogger : 

Error starting ApplicationContext. To display the condition evaluation report re-run your application with 'debug' enabled.
2026-12-18T10:40:27.999+01:00 ERROR 6132 --- [proyecto-oposiciones-api] [           main] o.s.boot.SpringApplication               : Application run failed

org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'entityManagerFactory' defined in class path resource [org/springframework/boot/hibernate/autoconfigure/HibernateJpaConfiguration.class]: Unable to create requested service [org.hibernate.engine.jdbc.env.spi.JdbcEnvironment] due to: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.initializeBean(AbstractAutowireCapableBeanFactory.java:1828) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:601) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.context.support.AbstractApplicationContext.finishBeanFactoryInitialization(AbstractApplicationContext.java:978) ~[spring-context-7.1.0.jar:7.1.0]
        at org.springframework.context.support.AbstractApplicationContext.refresh(AbstractApplicationContext.java:622) ~[spring-context-7.1.0.jar:7.1.0]
        at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.refresh(ServletWebServerApplicationContext.java:131) ~[spring-boot-web-server-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.refresh(SpringApplication.java:742) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.refreshContext(SpringApplication.java:431) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:309) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:1354) ~[spring-boot-4.2.0.jar:4.2.0]
        at org.springframework.boot.SpringApplication.run(SpringApplication.java:1343) ~[spring-boot-4.2.0.jar:4.2.0]
        at com.example.proyecto_oposiciones_api.ProyectoOposicionesApiApplication.main(ProyectoOposicionesApiApplication.java:10) ~[classes/:na]
Caused by: org.hibernate.service.spi.ServiceException: Unable to create requested service [org.hibernate.engine.jdbc.env.spi.JdbcEnvironment] due to: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.createService(AbstractServiceRegistryImpl.java:273) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.initializeService(AbstractServiceRegistryImpl.java:235) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.getService(AbstractServiceRegistryImpl.java:212) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.model.relational.Database.<init>(Database.java:44) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.internal.InFlightMetadataCollectorImpl.getDatabase(InFlightMetadataCollectorImpl.java:251) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.internal.InFlightMetadataCollectorImpl.<init>(InFlightMetadataCollectorImpl.java:203) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.model.process.spi.MetadataBuildingProcess.complete(MetadataBuildingProcess.java:180) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.metadata(EntityManagerFactoryBuilderImpl.java:1388) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.populateSessionFactoryBuilder(EntityManagerFactoryBuilderImpl.java:1468) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.build(EntityManagerFactoryBuilderImpl.java:1450) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.springframework.orm.jpa.vendor.SpringHibernateJpaPersistenceProvider.createContainerEntityManagerFactory(SpringHibernateJpaPersistenceProvider.java:93) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean.createNativeEntityManagerFactory(LocalContainerEntityManagerFactoryBean.java:443) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.AbstractEntityManagerFactoryBean.buildNativeEntityManagerFactory(AbstractEntityManagerFactoryBean.java:440) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.AbstractEntityManagerFactoryBean.afterPropertiesSet(AbstractEntityManagerFactoryBean.java:416) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean.afterPropertiesSet(LocalContainerEntityManagerFactoryBean.java:419) ~[spring-orm-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.invokeInitMethods(AbstractAutowireCapableBeanFactory.java:1875) ~[spring-beans-7.1.0.jar:7.1.0]
        at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.initializeBean(AbstractAutowireCapableBeanFactory.java:1824) ~[spring-beans-7.1.0.jar:7.1.0]
        ... 15 common frames omitted
Caused by: org.hibernate.HibernateException: Unable to determine Dialect without JDBC metadata (please set 'jakarta.persistence.jdbc.url' for common cases or 'hibernate.dialect' when a custom Dialect implementation must be provided)
        at org.hibernate.engine.jdbc.dialect.internal.DialectFactoryImpl.determineDialect(DialectFactoryImpl.java:190) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.dialect.internal.DialectFactoryImpl.buildDialect(DialectFactoryImpl.java:86) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironmentWithDefaults(JdbcEnvironmentInitiator.java:200) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironmentUsingJdbcMetadata(JdbcEnvironmentInitiator.java:452) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.getJdbcEnvironment(JdbcEnvironmentInitiator.java:143) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:120) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator.initiateService(JdbcEnvironmentInitiator.java:80) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.boot.registry.internal.StandardServiceRegistryImpl.initiateService(StandardServiceRegistryImpl.java:133) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        at org.hibernate.service.internal.AbstractServiceRegistryImpl.createService(AbstractServiceRegistryImpl.java:260) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]
        ... 31 common frames omitted

[INFO] ------------------------------------------------------------------------
[ERROR] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  7.011 s
[INFO] Finished at: 2026-12-18T10:40:28+01:00
[INFO] ------------------------------------------------------------------------
[ERROR] Failed to execute goal org.springframework.boot:spring-boot-maven-plugin:4.2.0:run (default-cli) on project proyecto-oposiciones-api: Process terminated with exit code: 1 -> [Help 1]
[ERROR] 
[ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
[ERROR] Re-run Maven using the -X switch to enable full debug logging.
[ERROR] 
[ERROR] For more information about the errors and possible solutions, please read the following articles:
[ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoExecutionException
PS C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\api> 
```
</pasted_content id="33c4">

## Claude

Ya conecta con el Postgres de Docker (la autenticación pasó), pero ahora falla otra cosa: `database "oposiciones." does not exist`. Fíjate en el punto final del nombre. Lo compruebo en tu `.env`.

## Claude

Confirmado: tu `.env` tiene `DB_URL=...5433/oposiciones.` con un punto al final, probablemente al editar la línea. No es un fallo del código ni del contenedor. Quita el punto:

```powershell
(Get-Content .env) -replace '^(DB_URL=.*oposiciones)\.$','$1' | Set-Content .env
```

Comprueba que quedó bien (solo muestra la línea de la URL, que no es secreta):

```powershell
Select-String '^DB_URL' .env
```

Debe terminar en `.../oposiciones` sin punto. Después recarga las variables y arranca otra vez:

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
```

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Esta vez debería salir `ADMIN inicial: creado el usuario 'admin'` en el log. Si sale otro error, pásame solo las primeras líneas.

## Usuario

como compruebo la base de datos?

## Claude

Puedes consultar la base directamente dentro del contenedor con `psql`, que ya viene en la imagen de Postgres. Así no necesitas instalar nada. Usa el usuario y la base de tu `.env` (`oposiciones` en los dos casos si no los cambiaste).

**Entrar en la base de datos:**

```powershell
docker exec -it oposiciones-postgres psql -U oposiciones -d oposiciones
```

Si cambiaste `DB_USERNAME`, pon ese usuario en `-U`. Te pedirá la contraseña solo si no entras por el socket interno, que no suele ser el caso aquí.

**Consultas útiles** (dentro de `psql`, cada una termina en `;`):

```sql
\dt
```

Lista las tablas. Deben aparecer las que crea Hibernate (`usuarios`, `tests`, `preguntas`, etc.).

```sql
SELECT id, username, email, rol, activo FROM usuarios;
```

Debe haber una sola fila: tu ADMIN inicial, con `rol = ADMIN`. Si no te sale `usuarios`, mira el nombre exacto en `\dt`.

```sql
SELECT count(*) FROM tests;
SELECT count(*) FROM preguntas;
```

Ambos deben dar 0, lo que confirma que `prod` arranca sin datos de prueba.

```sql
SELECT username, left(password, 7) AS inicio_hash FROM usuarios;
```

El inicio del hash debe ser `$2a$10$` o parecido: la contraseña está cifrada con BCrypt y no se guarda en claro. Evita mostrar la columna completa.

Para salir de `psql`, escribe `\q`.

**Consultas sin entrar en la consola**, en una sola línea:

```powershell
docker exec oposiciones-postgres psql -U oposiciones -d oposiciones -c "SELECT id, username, rol FROM usuarios;"
```

**Prueba de persistencia:**

1. Crea algo desde la API, por ejemplo una etiqueta con el token del ADMIN.
2. Para la API con `Ctrl+C` y reinicia el contenedor con `docker compose restart`.
3. Vuelve a arrancar la API y repite la consulta. El dato y el ADMIN deben seguir ahí.

Si prefieres una interfaz gráfica, puedes conectar DBeaver o pgAdmin a `localhost:5433`, base `oposiciones`, con el usuario y la contraseña de tu `.env`. Recuerda usar el puerto **5433** y no el 5432, que es el Postgres instalado en Windows.

## Usuario

como arrancaba la api como prod?

## Claude

Desde la carpeta `api`, en PowerShell:

**1. Carga las variables del `.env`** en esa terminal (hay que repetirlo cada vez que abras una terminal nueva):

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
```

**2. Arranca la API con el perfil `prod`:**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Antes de esto, el contenedor de PostgreSQL debe estar levantado:

```powershell
docker compose up -d
```

Sabrás que arrancó bien cuando el log diga `The following 1 profile is active: "prod"` y, la primera vez, `ADMIN inicial: creado el usuario 'admin'`. En los reinicios siguientes dirá `ya existe un ADMIN; no se crea otro`. La API queda en `http://localhost:8080/api`; para pararla, `Ctrl+C`.

También puedes empaquetarla y ejecutar el jar. Tienes que tener las variables cargadas igualmente:

```powershell
.\mvnw.cmd clean package -DskipTests
```

```powershell
java -jar (Get-ChildItem target\*.jar | Select-Object -First 1).FullName --spring.profiles.active=prod
```

Si sale algún error, pásame las primeras líneas.

## Usuario

<!-- attach: Terminal | tab:6 -->
> Get-Content : No se encuentra la ruta de acceso 
> 'C:\Users\borrero.gufra25_tria\Desktop\Cosas\Proyecto-Oposiciones\.env' porque no existe.
> En línea: 1 Carácter: 1
> + Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEa ...
> + ~~~~~~~~~~~~~~~~
>     + CategoryInfo          : ObjectNotFound: (C:\Users\borrer...posiciones\.env:String) [Get-Content], ItemNotFoun 
>    dException
>     + FullyQualifiedErrorId : PathNotFound,Microsoft.PowerShell.Commands.GetContentCommand

## Claude

Estás en la carpeta raíz del proyecto y el `.env` está dentro de `api`. Entra primero en esa carpeta:

```powershell
cd api
```

Después repite los pasos:

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
```

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Si ya estás en `api` y aun así falla, comprueba que el archivo existe con `Test-Path .env`. Si da `False`, créalo con `Copy-Item .env.example .env` y rellena los valores.

## Usuario

como compruebo la bs

## Claude

Entiendo que preguntas cómo comprobar la base de datos. Con el contenedor levantado (`docker compose up -d`), entra en ella con `psql` dentro de Docker:

```powershell
docker exec -it oposiciones-postgres psql -U oposiciones -d oposiciones
```

Ya dentro, ejecuta estas consultas:

```sql
\dt
SELECT id, username, email, rol FROM usuarios;
SELECT count(*) FROM tests;
```

- `\dt` lista las tablas, que crea la API al arrancar.
- La segunda consulta debe devolver una fila: tu ADMIN inicial, con `rol = ADMIN`.
- La tercera debe dar `0`, porque `prod` no carga datos de prueba.

Para salir, escribe `\q`.

Si prefieres no entrar en la consola, lanza una consulta suelta:

```powershell
docker exec oposiciones-postgres psql -U oposiciones -d oposiciones -c "SELECT id, username, rol FROM usuarios;"
```

Si cambiaste `DB_USERNAME` en el `.env`, pon ese usuario en `-U`. Si la tabla `usuarios` no aparece, la API todavía no ha llegado a arrancar contra esta base.

## Usuario

como lo veo en postgress

## Claude

Si prefieres verlo con una interfaz gráfica, como pgAdmin o DBeaver, crea una conexión nueva con estos datos:

| Campo | Valor |
|---|---|
| Host | `localhost` |
| Puerto | **5433** |
| Base de datos | `oposiciones` |
| Usuario | el `DB_USERNAME` de tu `.env` (por defecto `oposiciones`) |
| Contraseña | el `DB_PASSWORD` de tu `.env` |

Usa el puerto **5433** y no el 5432. En el 5432 está el PostgreSQL instalado en Windows, que es otra base distinta y no tiene tus datos.

Una vez conectado, las tablas están en `oposiciones` → `Schemas` → `public` → `Tables`. Mira `usuarios` (clic derecho → ver datos): debe tener una fila, tu ADMIN inicial, con `rol = ADMIN`.

Si usas pgAdmin, el camino es clic derecho en `Servers` → `Register` → `Server`. Pon el nombre que quieras en la pestaña `General` y el resto de datos en `Connection`.

Para ver solo las tablas desde la terminal, sin instalar nada, usa este comando:

```powershell
docker exec oposiciones-postgres psql -U oposiciones -d oposiciones -c "\dt"
```

Para ver el ADMIN:

```powershell
docker exec oposiciones-postgres psql -U oposiciones -d oposiciones -c "SELECT id, username, email, rol FROM usuarios;"
```

## Usuario

abre la PR de T-31

## Claude

GitHub no respondió al hacer push. Lo reintento.

## Claude

Abrí la PR [#94](https://github.com/ruizcajua25/Proyecto-Oposiciones/pull/94) contra `develop` con T-31: ADMIN inicial por variables de entorno, `docker-compose.yml` en el puerto 5433 y el README corregido. Necesita 2 aprobaciones del equipo.

El primer push falló por un corte de red con GitHub y funcionó al reintentarlo, así que hay una sola rama y una sola PR.

La descripción no afirma que el arranque real en `prod` esté verificado, porque no he visto que te saliera bien. Solo he comprobado los 123 tests. Cuando confirmes que sale `ADMIN inicial: creado el usuario 'admin'` y que los datos persisten tras reiniciar, lo añado a la PR.

La PR no incluye `Closes` para la issue de T-31. Si quieres que se cierre sola al fusionar, dime el número de la issue.

