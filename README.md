# Proyecto Oposiciones

## Datos de prueba (perfil `dev`)

Al arrancar la API en `dev` (H2 en memoria, perfil por defecto) se cargan datos de ejemplo. No se cargan en `prod`.

| Usuario | Contraseña   | Rol   |
| ------- | ------------ | ----- |
| `admin` | `Admin1234`  | ADMIN |
| `user`  | `User1234`   | USER  |
| `maria` | `Maria1234`  | USER  |

Contenido: 8 etiquetas, 15 preguntas (con varias de respuesta múltiple), 6 tests (uno de ellos borrador, no visible para los usuarios) y realizaciones de ejemplo: acertadas, falladas, una de respuesta múltiple incompleta (todo o nada) y una en curso.

Los datos se recrean en cada arranque. Los tests de integración los desactivan (`app.datos-prueba.contenido=false`).

Aplicación web full-stack para la gestión y realización de tests de oposiciones, compuesta por una API REST en **Spring Boot** (`/api`) y un cliente web en **Angular** (`/web`).

- **Diseño en Figma:** [Proyecto Oposiciones — Figma](https://www.figma.com/design/DL77Ua2Towsnms8tKqFq73/Proyecto-Oposiciones?node-id=0-1&p=f&t=gaM8VCh00oxBmqEs-0)
- **Librería de gráficos:** *Pendiente de instalar* — Actualmente la interfaz utiliza **Bootstrap 5.3.8** y **ng-bootstrap 21.0.0** para componentes y estilos. *(<!-- TODO: añadir nombre y versión de la librería de gráficos cuando se instale en web/package.json -->)*

---

## 1. Requisitos previos

Asegúrate de tener instaladas las siguientes herramientas antes de arrancar el proyecto:

| Herramienta | Versión / Notas |
| --- | --- |
| **Java (JDK)** | Versión configurada en `api/pom.xml` (21 recomendada) |
| **Maven** | Incluido mediante el wrapper (`./mvnw` o `mvnw.cmd`) |
| **Node.js** | Versión LTS compatible con Angular 22 |
| **npm** | `11.19.0` (indicado en `packageManager` de `web/package.json`) |
| **Angular CLI** | `^22.2.2` (se instala con `npm install` dentro de `/web`) |
| **Git** | Para clonar y gestionar ramas |

---

## 2. Estructura del repositorio

```text
Proyecto-Oposiciones/
├── api/                          # Backend REST en Spring Boot
│   ├── src/main/java/.../
│   │   ├── common/error/         # Excepciones de dominio y GlobalExceptionHandler (ProblemDetail RFC 7807)
│   │   ├── config/               # Configuraciones generales de Spring
│   │   ├── etiqueta/             # Gestión de etiquetas de tests
│   │   ├── health/               # Endpoint de comprobación de estado
│   │   ├── pregunta/             # Dominio, DTOs, repositorio, servicio y controlador CRUD de preguntas/respuestas
│   │   ├── realizacion/          # Registro y corrección de realizaciones de tests
│   │   ├── security/             # Configuración de Spring Security y JWT
│   │   ├── test/                 # Gestión de tests y relación TestPregunta
│   │   └── usuario/              # Entidad Usuario, roles y repositorio
│   ├── src/main/resources/       # application*.properties / yml y datos iniciales
│   ├── src/test/java/.../        # Tests de integración (MockMvc)
│   └── pom.xml                   # Dependencias Maven del backend
├── web/                          # Frontend en Angular 22 (componentes standalone)
│   ├── src/
│   │   ├── app/
│   │   │   ├── core/             # Servicios singleton, guards, interceptores y modelos
│   │   │   ├── shared/           # Componentes, pipes y utilidades reutilizables
│   │   │   ├── components/       # Componentes de layout/navegación (p. ej. menú por rol)
│   │   │   ├── pages/            # Vistas principales (login, registro, etiquetas, preguntas, etc.)
│   │   │   ├── app.config.ts     # Proveedores e interceptores globales
│   │   │   └── app.routes.ts     # Definición de rutas y guards
│   │   └── environments/         # environment.ts (dev) y environment.prod.ts (prod)
│   ├── angular.json              # Configuración de build y fileReplacements
│   └── package.json              # Dependencias y scripts npm
└── README.md
```

---

## 3. Arranque en desarrollo (`dev`)

### 3.1. Backend (`/api`)

Desde la raíz del repositorio:

```bash
cd api
```

- **Linux / macOS:**
  ```bash
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
  ```
- **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
  ```

La API quedará disponible por defecto en `http://localhost:8080`.

### 3.2. Frontend (`/web`)

En otra terminal, desde la raíz del repositorio:

```bash
cd web
npm install
npm start
```

El servidor de desarrollo de Angular (`ng serve`) arrancará en `http://localhost:4200` usando la configuración de `src/environments/environment.ts`.

---

## 4. Arranque y compilación en producción (`prod`)

### 4.1. Backend (`/api`)

1. Copia `api/.env.example` a `api/.env` y rellena los valores (ver sección 5). `.env` está en `.gitignore`.
2. Levanta PostgreSQL en local con Docker (el volumen `oposiciones-datos` conserva los datos). El contenedor publica el puerto **5433** (no el 5432) para no chocar con un PostgreSQL ya instalado en el equipo; por eso `DB_URL` apunta a `localhost:5433`:

```bash
cd api
docker compose up -d
```

3. Carga las variables del `.env` en la terminal y arranca la API con el perfil `prod`.

PowerShell:

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#\s].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "env:$k" $v }
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Bash:

```bash
set -a; source .env; set +a
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

También se puede empaquetar: `./mvnw clean package -DskipTests` y `java -jar target/*.jar --spring.profiles.active=prod`.

**Comportamiento de `prod`:**

- Arranca con la base de datos vacía: no se cargan datos de prueba (solo existen en `dev`). El esquema se crea la primera vez (`ddl-auto=update`).
- Los datos persisten entre reinicios de la API y del contenedor. Para empezar de cero: `docker compose down -v`.
- **ADMIN inicial:** si defines `ADMIN_USERNAME`, `ADMIN_EMAIL` y `ADMIN_PASSWORD`, la API crea ese ADMIN al arrancar, solo si todavía no existe ningún ADMIN (reiniciar no lo recrea ni cambia su contraseña). Sin las tres variables no se crea ninguno; si faltan algunas o no cumplen las reglas del registro, la API no arranca y indica cuál falla.
- Comprobación rápida: `POST http://localhost:8080/api/auth/login` con el ADMIN inicial devuelve el token. Reinicia la API y repítelo para confirmar que persiste.

### 4.2. Frontend (`/web`)

Al compilar en producción, Angular aplica el `fileReplacements` definido en `angular.json` para sustituir `environment.ts` por `environment.prod.ts`:

```bash
cd web
npm ci
npm run build
```

Los archivos estáticos optimizados se generarán en `web/dist/` listos para servirse desde tu servidor web (Nginx, Apache, etc.).

---

## 5. Variables de entorno

> **Importante:** Nunca subas contraseñas ni claves JWT reales al repositorio. En producción, define estas variables en el entorno de ejecución o en un archivo `.env` ignorado por Git.

| Variable | Entorno | Descripción | Ejemplo |
| --- | --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` / `prod` | Perfil activo de Spring Boot (por defecto `dev`) | `prod` |
| `DB_URL` | `prod` | URL JDBC de conexión a la base de datos | `jdbc:postgresql://localhost:5433/oposiciones` |
| `DB_USERNAME` | `prod` | Usuario de la base de datos | `oposiciones` |
| `DB_PASSWORD` | `prod` | Contraseña de la base de datos | `********` |
| `JWT_SECRET` | `prod` | Clave secreta para firmar/validar tokens JWT (mínimo 32 caracteres) | `<clave-larga-aleatoria>` |
| `ADMIN_USERNAME` | `prod` (opcional) | Usuario del ADMIN inicial | `admin` |
| `ADMIN_EMAIL` | `prod` (opcional) | Correo del ADMIN inicial | `admin@tu-dominio.com` |
| `ADMIN_PASSWORD` | `prod` (opcional) | Contraseña del ADMIN inicial (8-72 caracteres, letra y número) | `********` |
| `APP_CORS_ALLOWED_ORIGINS` | `prod` (opcional) | Orígenes permitidos para el frontend (por defecto `http://localhost:4200`) | `https://tu-dominio.com` |


En el frontend (`/web`), la URL base de la API se configura en:
- **Desarrollo:** `web/src/environments/environment.ts` (`apiUrl`)
- **Producción:** `web/src/environments/environment.prod.ts` (`apiUrl`)

---

## 6. Usuarios de prueba (entorno `dev`)

En el perfil de desarrollo se utilizan los siguientes usuarios de prueba para verificar los distintos roles:

| Rol | Usuario (`username`) | Contraseña | Acceso |
| --- | --- | --- | --- |
| `ADMIN` | `admin` | *(definida en la carga inicial de `dev`)* | Gestión completa (etiquetas, preguntas, tests, etc.) |
| `USER` | `user` | *(definida en la carga inicial de `dev`)* | Realización de tests y consulta de resultados |

*(Nota: verifica y actualiza aquí las credenciales exactas creadas en tu clase `DataInitializer` / `data.sql` de `api/src/main/resources/`).*

---

## 7. Ejecutar los tests

- **Backend (`/api`):**
  ```bash
  cd api
  ./mvnw test
  ```
- **Frontend (`/web`, usando Vitest):**
  ```bash
  cd web
  npm test
  ```

---

## 8. Solución de problemas frecuentes

- **Puerto `8080` o `4200` ocupado:** Cierra el proceso que lo esté utilizando o cambia el puerto (`--server.port=8081` en Spring Boot o `ng serve --port 4201` en Angular).
- **Error de CORS en el navegador:** Comprueba que el origen del frontend (`http://localhost:4200`) está permitido en la configuración de CORS del backend.
- **Error `401 Unauthorized` o `403 Forbidden`:** Asegúrate de haber iniciado sesión con un usuario cuyo rol (`ADMIN` / `USER`) tenga permisos sobre la ruta solicitada y de que el token JWT se envía en la cabecera `Authorization: Bearer <token>`.

---

## 9. Ideas

Resultado de la sesión de brainstorming de la T-39 (sesión en `ia/ia_fran_borrero/`). Se partió de las funcionalidades ya implementadas y de lo que ofrecen apps similares de preparación de oposiciones y tests (OpositaTest, Metodea, OpositApp, Testea, Sólo Test, EUREKA opoTEST), según sus fichas en tiendas de apps y comparativas.

### 9.1. Ya implementado

- Registro, login con JWT, cambio de contraseña y menú por rol (ADMIN / USER).
- Gestión de etiquetas, preguntas (con varias respuestas correctas) y tests, con puntuación por pregunta y filtros.
- Catálogo de tests, realización con recarga de una realización en curso y resultado detallado.
- Historial de realizaciones y estadísticas del usuario con gráficos.
- Extras: barajar preguntas y respuestas al realizar (T-40) y repasar solo las falladas (T-41).

### 9.2. Ideas priorizadas

Prioridad según el valor para el opositor frente al esfuerzo. Entre paréntesis, apps que ya lo ofrecen.

| # | Idea | Prioridad | Justificación |
| --- | --- | --- | --- |
| 1 | Test personalizado: elegir etiquetas, número de preguntas, tiempo y penalización por fallo (OpositaTest, Testea, Sólo Test) | Alta | Es lo más repetido en las apps; reutiliza etiquetas y realizaciones. |
| 2 | Test con todas mis preguntas falladas o en blanco, de todos los tests (OpositaTest) | Alta | Hoy el repaso es por resultado; unificarlo cubre el hueco principal de estudio. |
| 3 | Simulacro con cronómetro y penalización configurable (Testea) | Alta | Reproduce las condiciones reales del examen y hace realista la nota. |
| 4 | Explicación o justificación en cada respuesta (OpositaTest) | Media | Convierte cada fallo en aprendizaje; solo añade un campo de texto a la respuesta. |
| 5 | Seguimiento de preguntas falladas de forma repetida | Media | Señala los puntos débiles reales; los datos ya están en las realizaciones. |
| 6 | Progreso por temas, agrupando estadísticas por etiqueta (OpositApp) | Media | Indica qué repasar; las estadísticas actuales son solo por test. |
| 7 | Racha diaria y objetivo semanal de tests (OpositApp, gamificación) | Media | Fomenta la constancia, que es lo que más pesa en una preparación larga. |
| 8 | Marcar preguntas para revisar antes de entregar | Media | Permite dejar dudas y volver a ellas, como en el examen real. |
| 9 | Exámenes oficiales anteriores como tests etiquetados (OpositaTest, EUREKA opoTEST) | Media | Es cargar contenido con una etiqueta, sin programar; aporta mucho valor. |
| 10 | Importar preguntas desde CSV o Excel | Baja | Ahorra mucho tiempo al administrador al cargar bancos grandes. |
| 11 | Repaso espaciado y flashcards (Metodea, OpositApp, Anki) | Baja | Mejora la retención, pero exige un algoritmo y un modelo de datos nuevo. |
| 12 | Planificador de estudio por ciclos (Opotracker, OpoTime) | Baja | Útil, pero es otro producto dentro de la aplicación. |
| 13 | Retos y ranking entre opositores (OpositaTest) | Baja | Motiva, pero exige decisiones de privacidad y de anonimato. |
| 14 | Modo sin conexión (Metodea) | Baja | Costoso en una aplicación web con API; mucho esfuerzo para el valor que aporta aquí. |
| 15 | Tutor con IA (Metodea) | Baja | El más caro y no es necesario para el alcance actual. |
