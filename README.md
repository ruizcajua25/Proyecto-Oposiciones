# Aula Opositora (Proyecto Oposiciones)

Aplicación web full-stack para preparar oposiciones mediante tests. El administrador gestiona etiquetas, preguntas y tests; el opositor los realiza en modo práctica o simulacro, repasa sus fallos y consulta su historial y estadísticas.

Monorepo con una API REST en **Spring Boot** (`/api`) y un cliente **Angular** (`/web`).

- **Diseño en Figma:** [Proyecto Oposiciones](https://www.figma.com/design/DL77Ua2Towsnms8tKqFq73/Proyecto-Oposiciones?node-id=0-1&p=f&t=gaM8VCh00oxBmqEs-0)
- **Modelo de datos:** [Entidades.md](Entidades.md)
- **Guía del equipo:** [Intrucciones_equipo.md](Intrucciones_equipo.md)
- **Tablero:** [Kanban.md](Kanban.md)

## 1. Funcionalidades

**Opositor (rol `USER`)**

- Registro, inicio de sesión (con usuario o correo) y cambio de contraseña.
- Catálogo de tests con estadísticas propias de cada uno (intentos, nota media, mejor y última nota, tendencia y tiempo medio).
- Realización de tests en **modo práctica** (corrección al momento) o **modo simulacro** (cuenta atrás de 90 segundos por pregunta y entrega automática).
- Preguntas y respuestas en orden aleatorio, botón para limpiar una respuesta y recuperación de una realización en curso.
- Resultado detallado, historial paginado y estadísticas con gráficos.
- Repaso de las preguntas falladas o en blanco, de un resultado o de todos los tests.

**Administrador (rol `ADMIN`)**

- Gestión de etiquetas, preguntas (de 2 a 6 respuestas, una o varias correctas) y tests (publicados o borradores).
- Composición de cada test con puntuación y orden por pregunta.
- Filtros de preguntas por enunciado y fechas, y orden por número de tests en los que aparecen.

**Limitaciones conocidas**

- El tiempo límite del simulacro solo lo controla el navegador; la API no lo comprueba al entregar.
- No hay penalización por fallo.
- Las respuestas solo se guardan al entregar. Si sales de un test o recargas la página, puedes continuar la realización, pero hay que volver a marcar las respuestas.
- Una realización en curso conserva el modo con el que se inició, aunque al volver a entrar se elija otro.

## 2. Tecnologías

| Parte | Tecnologías |
| --- | --- |
| API | Java 25, Spring Boot 4.2 (Web MVC, Data JPA, Validation, Security, OAuth2 Resource Server para JWT), Lombok |
| Base de datos | H2 en memoria (`dev`), PostgreSQL 17 (`prod`) |
| Web | Angular 22 (componentes standalone), TypeScript 6, Bootstrap 5.3, ng-bootstrap 21 |
| Gráficos | Chart.js 4.6 con ng2-charts 11 |
| Pruebas | JUnit y MockMvc (API), Vitest (web) |

## 3. Requisitos previos

| Herramienta | Versión / notas |
| --- | --- |
| JDK | **25**, con `JAVA_HOME` apuntando a él |
| Maven | No hace falta: se usa el wrapper (`mvnw` / `mvnw.cmd`) |
| Node.js | 22 o superior |
| npm | 11 (`packageManager` de `web/package.json`) |
| Docker | Solo para probar `prod` en local |

## 4. Arranque en desarrollo (`dev`)

API (perfil `dev` por defecto, sin configurar nada). En Windows:

```powershell
cd api
.\mvnw.cmd spring-boot:run
```

En Linux o macOS: `./mvnw spring-boot:run`.

Web, en otra terminal:

```bash
cd web
npm ci      # solo la primera vez o si cambia package-lock.json
npm start
```

| Servicio | URL |
| --- | --- |
| Web | http://localhost:4200 |
| API | http://localhost:8080/api |
| Consola H2 | http://localhost:8080/h2-console (JDBC `jdbc:h2:mem:oposiciones`, usuario `sa`, sin contraseña) |

### Datos de prueba

Solo en `dev`. Se recrean en cada arranque.

| Usuario | Contraseña | Rol |
| --- | --- | --- |
| `admin` | `Admin1234` | ADMIN |
| `user` | `User1234` | USER |
| `maria` | `Maria1234` | USER |

Incluyen 10 etiquetas, unas 50 preguntas (varias de respuesta múltiple), 31 tests (25 publicados y 6 borradores) y realizaciones de ejemplo, entre ellas una en curso.

## 5. Producción (`prod`)

1. Copia `api/.env.example` a `api/.env` y rellena los valores. `.env` está en `.gitignore`.
2. Levanta PostgreSQL con Docker. Publica el puerto **5433** para no chocar con un PostgreSQL ya instalado:

```bash
cd api
docker compose up -d
```

3. Carga las variables y arranca la API. En PowerShell:

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

En Bash:

```bash
set -a; source .env; set +a
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

- La base de datos empieza vacía y persiste entre reinicios (`ddl-auto=update`). Para empezar de cero: `docker compose down -v`.
- Si defines `ADMIN_USERNAME`, `ADMIN_EMAIL` y `ADMIN_PASSWORD`, la API crea ese administrador cuando todavía no existe ninguno. Puede hacerse en cualquier arranque, no solo en el primero. Si ya hay un ADMIN, las variables se ignoran y su contraseña no cambia.

Web:

```bash
cd web
npm ci
npm run build
```

Los estáticos se generan en `web/dist/web`. Antes de desplegar, cambia `apiUrl` en `web/src/environments/environment.prod.ts`: ahora contiene una URL de ejemplo.

### Variables de entorno

Nunca subas contraseñas ni claves reales al repositorio.

| Variable | Obligatoria en `prod` | Descripción |
| --- | --- | --- |
| `DB_URL` | Sí | URL JDBC, p. ej. `jdbc:postgresql://localhost:5433/oposiciones` |
| `DB_USERNAME` | Sí | Usuario de la base de datos |
| `DB_PASSWORD` | Sí | Contraseña de la base de datos |
| `JWT_SECRET` | Sí | Clave de firma del JWT (mínimo 32 caracteres) |
| `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` | No | Administrador inicial |
| `APP_CORS_ALLOWED_ORIGINS` | No | Orígenes permitidos (por defecto `http://localhost:4200`) |

## 6. API

Todas las rutas exigen un token `Authorization: Bearer <token>` salvo el registro, el login y la comprobación de estado. Los errores se devuelven como Problem Details.

| Ruta | Acceso | Uso |
| --- | --- | --- |
| `GET /api/health` | Público | Estado del servicio |
| `POST /api/auth/register`, `POST /api/auth/login` | Público | Registro y login |
| `PUT /api/auth/password` | Autenticado | Cambio de contraseña |
| `/api/etiquetas` | Lectura: autenticado; escritura: ADMIN | CRUD de etiquetas |
| `/api/preguntas` | ADMIN | CRUD, filtros `texto`, `desde`, `hasta` y orden `numeroTests` |
| `/api/tests` | Lectura: autenticado; escritura y `/estado`: ADMIN | CRUD con filtros; borrado lógico |
| `/api/tests/{id}/preguntas` | ADMIN | Composición del test |
| `POST /api/tests/{id}/realizaciones` | Autenticado | Iniciar o continuar (`PRACTICA` o `SIMULACRO`) |
| `/api/realizaciones` | Autenticado (solo las propias) | Historial, detalle, `/{id}/en-curso`, `/{id}/comprobar`, `/{id}/finalizar` y repaso |
| `GET /api/estadisticas` | Autenticado | Resumen, evolución y aciertos por etiqueta y test |
| `GET /api/estadisticas/por-test` | USER | Datos de cada test para el catálogo |

## 7. Estructura del repositorio

```text
Proyecto-Oposiciones/
├── api/src/main/java/com/example/proyecto_oposiciones_api/
│   ├── common/error/   # Excepciones de dominio y manejador ProblemDetail
│   ├── config/         # Datos de prueba (dev), admin inicial (prod), JWT
│   ├── security/       # Spring Security y JWT
│   ├── usuario/        # Autenticación y usuarios
│   ├── etiqueta/  pregunta/  test/  realizacion/  estadistica/  health/
├── web/src/app/
│   ├── core/           # Guards, interceptor y servicios globales
│   ├── components/     # Menú y formularios reutilizables
│   ├── pages/          # Vistas
│   ├── services/       # Llamadas a la API
│   └── shared/         # Modelos y utilidades
├── AGENTS.md           # Contexto para asistentes de IA (CLAUDE.md lo importa)
├── ia/                 # Conversaciones con IA de cada miembro
├── .claude/skills/run/ # Skill /run para levantar el proyecto
└── Entidades.md · Intrucciones_equipo.md · Kanban.md · README.md
```

## 8. Pruebas

```bash
cd api
./mvnw test
```

```bash
cd web
npm test
```

## 9. Solución de problemas

- **Puerto `8080` o `4200` ocupado:** cierra el proceso que lo usa o cambia el puerto (`--server.port=8081`, `ng serve --port 4201`).
- **`Unable to establish loopback connection` al arrancar la API en Windows:** usa un directorio temporal corto (crea `C:\jtmp` y define `JAVA_TOOL_OPTIONS=-Djdk.net.unixdomain.tmpdir=C:\jtmp`).
- **Error de CORS:** comprueba que el origen de la web está en `APP_CORS_ALLOWED_ORIGINS`.
- **`401` o `403`:** inicia sesión con un usuario cuyo rol tenga permiso sobre la ruta.

## 10. Ideas

Resultado del brainstorming de la T-39 (sesión en `ia/ia_fran_borrero/`), a partir de lo que ofrecen apps como OpositaTest, Metodea, OpositApp, Testea, Sólo Test y EUREKA opoTEST.

### 10.1. Ideas ya incorporadas

- Repasar con todas las preguntas falladas o en blanco (T-64).
- Simulacro con cronómetro (T-63). La penalización configurable queda pendiente.

### 10.2. Ideas pendientes

| # | Idea | Prioridad | Justificación |
| --- | --- | --- | --- |
| 1 | Test personalizado: elegir etiquetas, número de preguntas, tiempo y penalización | Alta | Es lo más repetido en las apps; reutiliza etiquetas y realizaciones. |
| 2 | Penalización configurable en el simulacro | Alta | Hace realista la nota. |
| 3 | Explicación en cada respuesta | Media | Convierte cada fallo en aprendizaje. |
| 4 | Seguimiento de preguntas falladas repetidamente | Media | Señala los puntos débiles reales. |
| 5 | Racha diaria y objetivo semanal | Media | Fomenta la constancia. |
| 6 | Marcar preguntas para revisar antes de entregar | Media | Permite volver a las dudas, como en el examen. |
| 7 | Exámenes oficiales anteriores como tests etiquetados | Media | Es cargar contenido, sin programar. |
| 8 | Importar preguntas desde CSV o Excel | Baja | Ahorra tiempo al cargar bancos grandes. |
| 9 | Repaso espaciado y flashcards | Baja | Exige un algoritmo y un modelo nuevo. |
| 10 | Planificador de estudio | Baja | Es otro producto dentro de la aplicación. |
| 11 | Retos y ranking | Baja | Exige decisiones de privacidad. |
| 12 | Modo sin conexión | Baja | Mucho esfuerzo para su valor aquí. |
| 13 | Tutor con IA | Baja | Caro y fuera del alcance actual. |
