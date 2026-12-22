# KANBAN.md — Proyecto «App de estudio de oposiciones» (v1.0)

> **Entrega:** commit con tag `v1.0` en `main` **antes de las 11:00 del 23-12-2026**. Objetivo interno: tag creado a las 10:00.
> **Equipo:** Juan (Team Leader) · Fran · Chema · Marta
> **Repositorio:** monorepo con `/api` (Spring Boot) y `/web` (Angular). Detalles en `Intrucciones_equipo.md` y `Entidades.md`.

## 1. Reglas del tablero

| Columna       | Equivalente en GitHub Projects | Límite WIP                             |
| ------------- | ------------------------------ | -------------------------------------- |
| `Por hacer`   | Todo                           | —                                      |
| `En progreso` | In Progress                    | **2 por persona** (8 en total)         |
| `En revisión` | In Review                      | **2 en total** (1 por cada 2 miembros) |
| `Terminado`   | Done                           | —                                      |

- Una tarjeta = una issue de GitHub (título `[T-xx] ...`) = una rama `feature/T-xx-...` = una PR.
- Si una columna está llena, no se empuja una tarjeta nueva: primero se desbloquea lo que hay (revisar antes que empezar).
- Para saber cuándo se mueve cada tarjeta, ver `Intrucciones_equipo.md`, sección 5.
- **Prioridad:** `Alta` (bloquea o es requisito mínimo del PDF), `Media`, `Baja` (extras opcionales).
- **Etiquetas:** `api`, `web`, `db`, `devops`, `qa`, `docs`, `diseño`, `ia`.
- Las estimaciones son en horas netas, orientativas.

## 2. Hitos

| Hito                         | Fechas                                                                           | Contenido                                                                         |
| ---------------------------- | -------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| **H0 Fundación**             | lun 14 – mar 15 dic                                                              | Repo, protección de ramas, esqueletos, Figma                                      |
| **H1 Núcleo API**            | 15 – 17 dic                                                                      | Entidades, seguridad, CRUD base                                                   |
| **H2 Flujo completo**        | 17 – 19 dic                                                                      | Pantallas de gestión y realización de test                                        |
| **H3 Cierre funcional**      | 19 – 21 dic                                                                      | Resultados, estadísticas, datos de prueba, prod, QA (el fin de semana es colchón) |
| **H4 Congelación y entrega** | mar 22 dic 18:00 _feature freeze_; mié 23 dic hasta las 10:00 verificación y tag | `develop` → `main`, tag `v1.0`                                                    |

## 3. Tablero

Estado a 22-12-2026, según las issues y las PR fusionadas en `develop`. Las casillas de los criterios de cada tarjeta no se han revisado una a una.

### Por hacer

| ID   | Título                                                      | Asignado | Prioridad | Etiquetas           | Est.  | Hito |
| ---- | ----------------------------------------------------------- | -------- | --------- | ------------------- | ----- | ---- |
| T-38 | Congelación, verificación final y tag `v1.0`                | Fran     | Alta      | `devops` `qa`       | 1,5 h | H4   |

### En progreso

Sus issues siguen abiertas.

| ID   | Título                                                      | Asignado | Prioridad | Etiquetas           | Est.  | Hito |
| ---- | ----------------------------------------------------------- | -------- | --------- | ------------------- | ----- | ---- |
| T-34 | Exportar sesiones de IA a `/ia/juan/`                       | Juan     | Alta      | `ia` `docs`         | 0,5 h | H4   |
| T-35 | Exportar sesiones de IA a `/ia/fran/`                       | Fran     | Alta      | `ia` `docs`         | 0,5 h | H4   |
| T-36 | Exportar sesiones de IA a `/ia/chema/`                      | Chema    | Alta      | `ia` `docs`         | 0,5 h | H4   |
| T-37 | Exportar sesiones de IA a `/ia/marta/`                      | Marta    | Alta      | `ia` `docs`         | 0,5 h | H4   |

### En revisión

Sin tarjetas.

### Terminado

| ID   | Título                                                      | Asignado | Prioridad | Etiquetas           | Est.  | Hito |
| ---- | ----------------------------------------------------------- | -------- | --------- | ------------------- | ----- | ---- |
| T-01 | Monorepo y estructura base                                  | Fran     | Alta      | `devops` `docs`     | 1,5 h | H0   |
| T-02 | Protección de ramas, plantillas y GitHub Project            | Fran     | Alta      | `devops`            | 1,5 h | H0   |
| T-03 | Esqueleto API Spring Boot con perfiles dev/prod             | Fran     | Alta      | `api` `db` `devops` | 3 h   | H0   |
| T-04 | Esqueleto Angular con environments dev/prod                 | Chema    | Alta      | `web`               | 3 h   | H0   |
| T-05 | Figma: acceso, layout y menús por rol                       | Marta    | Alta      | `diseño`            | 2 h   | H0   |
| T-06 | Figma: gestión de tests y etiquetas                         | Fran     | Alta      | `diseño`            | 2 h   | H0   |
| T-07 | Figma: gestión de preguntas                                 | Chema    | Alta      | `diseño`            | 2 h   | H0   |
| T-08 | Figma: realización, resultados y estadísticas               | Marta    | Alta      | `diseño`            | 2 h   | H0   |
| T-09 | Entidad Usuario y enum Rol                                  | Juan     | Alta      | `api` `db`          | 2,5 h | H1   |
| T-10 | Registro de usuarios (API + Web)                            | Juan     | Alta      | `api` `web`         | 5 h   | H1   |
| T-11 | Login y emisión de JWT (API + Web)                          | Juan     | Alta      | `api` `web`         | 7 h   | H1   |
| T-12 | Interceptor JWT, AuthGuard y menú por rol                   | Chema    | Alta      | `web`               | 4 h   | H2   |
| T-13 | Cambio de contraseña (API + Web)                            | Juan     | Alta      | `api` `web`         | 4 h   | H2   |
| T-14 | Gestión unificada de errores con Problem Details            | Chema    | Alta      | `api`               | 3 h   | H1   |
| T-15 | Entidades Etiqueta, Test y TestPregunta                     | Fran     | Alta      | `api` `db`          | 2,5 h | H1   |
| T-16 | CRUD de etiquetas (API + Web)                               | Fran     | Alta      | `api` `web`         | 4,5 h | H1   |
| T-17 | API CRUD de tests con paginación y filtros                  | Fran     | Alta      | `api`               | 5 h   | H1   |
| T-18 | Web: gestión de tests                                       | Fran     | Alta      | `web`               | 6 h   | H2   |
| T-19 | Asociar preguntas a un test con puntuación (API + Web)      | Marta    | Alta      | `api` `web`         | 6 h   | H2   |
| T-20 | Entidades Pregunta y Respuesta                              | Marta    | Alta      | `api` `db`          | 3 h   | H1   |
| T-21 | API CRUD de preguntas con respuestas                        | Chema    | Alta      | `api`               | 5 h   | H1   |
| T-22 | Web: gestión de preguntas                                   | Chema    | Alta      | `web`               | 6 h   | H2   |
| T-23 | Entidades RealizacionTest y RespuestaRealizacion            | Marta    | Alta      | `api` `db`          | 3 h   | H1   |
| T-24 | API: iniciar una realización                                | Marta    | Alta      | `api`               | 4 h   | H2   |
| T-25 | API: enviar respuestas y calcular resultado                 | Fran     | Alta      | `api`               | 5 h   | H2   |
| T-26 | Web: catálogo de tests y pantalla de realización            | Marta    | Alta      | `web`               | 6 h   | H2   |
| T-27 | Resultado e historial de realizaciones (API + Web)          | Fran     | Alta      | `api` `web`         | 5 h   | H3   |
| T-28 | API de estadísticas del usuario                             | Juan     | Alta      | `api`               | 3,5 h | H3   |
| T-29 | Web: estadísticas con librería de gráficos                  | Marta    | Alta      | `web`               | 5 h   | H3   |
| T-30 | Datos de prueba para el perfil dev                          | Juan     | Media     | `db` `api`          | 3 h   | H2   |
| T-31 | Verificación del perfil prod con PostgreSQL y admin inicial | Fran     | Alta      | `devops` `db`       | 3 h   | H3   |
| T-32 | Tests de integración API (auth, roles, cálculo)             | Juan     | Media     | `qa` `api`          | 4 h   | H3   |
| T-33 | README de arranque y entornos                               | Chema    | Media     | `docs`              | 2,5 h | H3   |
| T-39 | Brainstorming de funcionalidades extra                      | Fran     | Baja      | `docs`              | 1 h   | H3   |
| T-40 | Extra: barajar preguntas y respuestas al realizar           | Fran     | Baja      | `api` `web`         | 3 h   | H3   |
| T-41 | Extra: repetir solo las preguntas falladas                  | Marta    | Baja      | `api` `web`         | 4 h   | H3   |
| T-43 | API: endpoint para iniciar una realización (pendiente de T-24) | Marta    | Alta      | `api`               | 4 h   | H3   |
| T-43b | Web: página de inicio pública y flujo entre vistas          | Fran     | Media     | `web`               | 2 h   | H3   |
| T-44 | Web: quitar el mock de inicio de realización                | Chema    | Alta      | `web`               | 1,5 h | H3   |
| T-45 | API: permitir varias respuestas correctas en una pregunta   | Chema    | Alta      | `api`               | 1 h   | H3   |
| T-46 | QA: arreglar tests de PreguntaIntegracionTest y cubrir RN-05 | Fran     | Alta      | `qa` `api`          | 1,5 h | H3   |
| T-47 | Web: recarga de una realización en curso                    | Marta    | Media     | `web` `api`         | 2 h   | H3   |
| T-48 | Web: revisar el menú (estadísticas, iconos y duplicados)    | Chema    | Baja      | `web` `diseño`      | 1,5 h | H3   |
| T-49 | Limpieza de avisos de build y de la API                     | Fran     | Baja      | `api` `web`         | 1,5 h | H3   |
| T-50 | Web: mostrar aciertos y fallos al entregar un test          | Fran     | Alta      | `web`               | 2 h   | H3   |
| T-51 | Web: el historial no se actualiza al finalizar un test      | Fran     | Alta      | `web`               | 1,5 h | H3   |
| T-52 | Web: «Tests realizados» del inicio no se actualiza ni distingue finalizados | Fran     | Alta      | `web`               | 1,5 h | H3   |
| T-53 | Web: «Ver tests» del inicio debe llevar directamente al test | Chema    | Media     | `web` `diseño`      | 1,5 h | H3   |
| T-54 | Web: unificar el color de los botones «Ver tests» (#F08A30) | Chema    | Baja      | `web` `diseño`      | 1 h   | H3   |
| T-55 | Web (opcional): mejorar la vista principal                  | Juan     | Baja      | `web` `diseño`      | 2 h   | H3   |
| T-56 | Web: los tests de práctica no son accesibles desde su listado | Marta    | Media     | `web`               | 2 h   | H3   |
| T-57 | Extra: indicar en cuántos tests aparece cada pregunta       | Juan     | Baja      | `api` `web`         | 2 h   | H3   |
| T-58 | Web: el banco de preguntas de un test usa datos mock        | Juan     | Alta      | `web`               | 1,5 h | H3   |
| T-59 | Más datos de prueba para probar paginación y filtros        | Juan     | Media     | `api` `db`          | 1,5 h | H3   |
| T-60 | Web: que solo haga scroll el contenedor de contenido (aside y footer fijos) | Marta    | Media     | `web` `diseño`      | —     | H3   |
| T-61 | Web: estadísticas del historial en cada test del catálogo   | Chema    | Media     | `api` `web`         | —     | H3   |
| T-62 | Extra: desmarcar la respuesta seleccionada de una pregunta  | Fran     | Media     | `web`               | 2 h   | H3   |
| T-63 | Extra: modo simulacro con cronómetro o modo práctica        | Chema    | Media     | `api` `web`         | 6 h   | H3   |
| T-64 | Extra: test con todas mis preguntas falladas o en blanco    | Marta    | Media     | `api` `web`         | 5 h   | H3   |
| T-65 | Web: filtrar preguntas del administrador por enunciado, fechas y tests asociados | Fran     | Media     | `api` `web`         | —     | H3   |
| T-66 | Web: quitar la sección Historial del administrador | Fran     | Media     | `web`               | —     | H3   |
| T-67 | API: una ordenación (sort) inválida devuelve 400 y no 500 | Fran     | Media     | `api`               | —     | H3   |
| T-68 | Web: búsqueda dinámica | Marta    | Media     | `web`               | —     | H3   |

### Descartada

| ID   | Título                                                      | Asignado | Prioridad | Etiquetas           | Est.  | Hito |
| ---- | ----------------------------------------------------------- | -------- | --------- | ------------------- | ----- | ---- |
| T-42 | ~~Extra: CI con GitHub Actions (build y tests)~~ **(descartada)** | Fran     | Baja      | `devops` `qa`       | 2,5 h | H3   |


### Carga por persona (reparto planificado)

| Miembro | Núcleo (T-01…T-38) | Extras Baja | Foco vertical                           |
| ------- | ------------------ | ----------- | --------------------------------------- |
| Juan    | 29,5 h             | 1 h         | Usuarios, seguridad y autenticación     |
| Fran    | 32,5 h             | 2,5 h       | Tests y etiquetas, perfil prod          |
| Chema   | 32 h               | 3 h         | Preguntas y respuestas, errores, guards |
| Marta   | 34 h               | 4 h         | Realización, resultados y estadísticas  |

Cada miembro construye sus funcionalidades completas (entidad → endpoint → validación → servicio Angular → pantalla), como pide el PDF. Si alguien termina antes, coge la tarjeta de `Por hacer` con más prioridad respetando el WIP.

---

## 4. Detalle de tarjetas

### EPIC 0 — Fundación y DevOps

#### T-01 · Monorepo y estructura base

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `devops` `docs` · **Est.:** 1,5 h · **Depende de:** —
**Descripción:** Crear el repositorio con las carpetas `/api`, `/web` y `/ia/<nombre>/` (una por miembro), más `.gitignore`, `.editorconfig`, `README.md` mínimo y los tres ficheros de documentación en la raíz. Crear las ramas `main` y `develop`.
**Criterios de aceptación:**

- [ ] Los 4 miembros tienen acceso con permisos de escritura.
- [ ] Existen `/api`, `/web` e `/ia/juan|fran|chema|marta` (con `.gitkeep`).
- [ ] `Kanban.md`, `Entidades.md` e `Intrucciones_equipo.md` están en la raíz.
- [ ] `.gitignore` excluye `target/`, `node_modules/`, `.env` y ficheros de IDE.

#### T-02 · Protección de ramas, plantillas y GitHub Project

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `devops` · **Est.:** 1,5 h · **Depende de:** T-01
**Descripción:** Proteger `develop` (PR obligatoria + 2 aprobaciones, sin push directo, ramas actualizadas antes de fusionar) y `main` (solo PR desde `develop`). Crear plantillas de PR e issue, las etiquetas y el GitHub Project con las 4 columnas.
**Criterios de aceptación:**

- [ ] Un push directo a `develop` o `main` es rechazado.
- [ ] Una PR no se puede fusionar con menos de 2 aprobaciones.
- [ ] Hay plantilla de PR (checklist de `Intrucciones_equipo.md`) y de issue (descripción + criterios).
- [ ] El Project tiene las columnas `Por hacer`, `En progreso`, `En revisión`, `Terminado` y los límites WIP anotados.
- [ ] Las 42 tarjetas están creadas como issues y asignadas.

#### T-03 · Esqueleto API Spring Boot con perfiles dev/prod

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `api` `db` `devops` · **Est.:** 3 h · **Depende de:** T-01
**Descripción:** Crear el proyecto Spring Boot en `/api` con Web, Data JPA, Validation, Security, H2 y PostgreSQL. Configurar `application-dev` (H2 en memoria, consola H2, datos de prueba) y `application-prod` (PostgreSQL persistente, credenciales por variables de entorno). `spring.jpa.open-in-view=false`.
**Criterios de aceptación:**

- [ ] `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` arranca con H2 en memoria.
- [ ] El perfil `prod` lee URL, usuario, contraseña y secreto JWT de variables de entorno (nada sensible en el repo).
- [ ] Estructura de paquetes por funcionalidad acordada en `Intrucciones_equipo.md`.
- [ ] Un endpoint de salud responde 200 en ambos perfiles.

#### T-04 · Esqueleto Angular con environments dev/prod

**Asignado:** Chema · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 3 h · **Depende de:** T-01
**Descripción:** Crear la app Angular en `/web` con estructura `core/` (servicios globales, interceptores, guards), `shared/`, `pages/` y `components/`. Declarar `environment.ts` (dev) y `environment.prod.ts` (prod) con la URL base de la API, y dejar el routing configurado.
**Criterios de aceptación:**

- [ ] `ng serve` arranca y usa el entorno dev; `ng build --configuration production` usa el de prod.
- [ ] La URL de la API sale solo de los environments.
- [ ] Existe la estructura de carpetas y el routing con una página de ejemplo.

### EPIC 1 — Prototipado en Figma

#### T-05 · Figma: acceso, layout y menús por rol

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `diseño` · **Est.:** 2 h · **Depende de:** T-01
**Descripción:** Diseñar login, registro (rol USER), cambio de contraseña, layout general y los menús diferenciados USER/ADMIN. Establecer en el fichero de Figma los estilos base (colores, tipografía, componentes) que reutilizarán T-06, T-07 y T-08.
**Criterios de aceptación:**

- [ ] Pantallas de login, registro y cambio de contraseña con estados de error.
- [ ] Layout con menú para USER y menú para ADMIN.
- [ ] Enlace al fichero de Figma añadido al README.

#### T-06 · Figma: gestión de tests y etiquetas

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `diseño` · **Est.:** 2 h · **Depende de:** T-05 (estilos base)
**Descripción:** Prototipar el listado paginado de tests con filtros, el formulario de alta/edición de test (incluye etiquetas y asociación de preguntas con puntuación) y la gestión de etiquetas.
**Criterios de aceptación:**

- [ ] Listado, formulario y pantalla de etiquetas prototipados con navegación entre ellos.
- [ ] Coherentes con los estilos de T-05.

#### T-07 · Figma: gestión de preguntas

**Asignado:** Chema · **Prioridad:** Alta · **Etiquetas:** `diseño` · **Est.:** 2 h · **Depende de:** T-05
**Descripción:** Prototipar el listado paginado de preguntas y el formulario de pregunta con lista dinámica de respuestas y marca de correcta (una o varias).
**Criterios de aceptación:**

- [ ] Listado y formulario prototipados, con mensajes de validación (mín. 2 respuestas, ≥ 1 correcta).

#### T-08 · Figma: realización, resultados y estadísticas

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `diseño` · **Est.:** 2 h · **Depende de:** T-05
**Descripción:** Prototipar el catálogo de tests para el usuario, la pantalla de realización, el resultado, el historial y el panel de estadísticas con gráficos.
**Criterios de aceptación:**

- [ ] Flujo completo: elegir test → responder → ver resultado → ver estadísticas.
- [ ] Se indica qué tipo de gráfico se usará en cada estadística.

### EPIC 2 — Usuarios y seguridad

#### T-09 · Entidad Usuario y enum Rol

**Asignado:** Juan · **Prioridad:** Alta · **Etiquetas:** `api` `db` · **Est.:** 2,5 h · **Depende de:** T-03
**Descripción:** Implementar `Usuario` y `Rol` (`USER`, `ADMIN`) según `Entidades.md`, con su repositorio y restricciones de unicidad.
**Criterios de aceptación:**

- [ ] La tabla se genera con las restricciones de `Entidades.md` (unicidad de `username` y `email`).
- [ ] La contraseña se guarda siempre como hash BCrypt.
- [ ] Ninguna entidad `Usuario` sale por la API (solo DTO).

#### T-10 · Registro de usuarios (API + Web)

**Asignado:** Juan · **Prioridad:** Alta · **Etiquetas:** `api` `web` · **Est.:** 5 h · **Depende de:** T-09, T-14, T-04
**Descripción:** `POST /api/auth/register` crea un usuario con rol `USER` (el rol nunca viene del cliente). Pantalla de registro con Reactive Forms y mensajes de error.
**Criterios de aceptación:**

- [ ] Validación con Bean Validation (campos obligatorios, formato de email, contraseña mínima).
- [ ] `username` o `email` duplicado → 409 con Problem Details.
- [ ] Formulario con validaciones equivalentes en el cliente y errores del servidor mostrados.
- [ ] Tras registrarse se redirige al login.

#### T-11 · Login y emisión de JWT (API + Web)

**Asignado:** Juan · **Prioridad:** Alta · **Etiquetas:** `api` `web` · **Est.:** 7 h · **Depende de:** T-09, T-04
**Descripción:** `POST /api/auth/login` devuelve un JWT firmado con los roles. Configurar Spring Security sin estado con filtro JWT y reglas por rol (rutas de gestión → `ADMIN`; realización y estadísticas → `USER`). Pantalla de login y `AuthService` en Angular que guarda el token y el rol.
**Criterios de aceptación:**

- [ ] Credenciales válidas → 200 con token; inválidas → 401 Problem Details.
- [ ] Sin token → 401; con rol insuficiente → 403 (ambos con Problem Details).
- [ ] Secreto y caducidad del JWT por configuración, no fijos en el código.
- [ ] Login funcional en Angular para ambos roles.

#### T-12 · Interceptor JWT, AuthGuard y menú por rol

**Asignado:** Chema · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 4 h · **Depende de:** T-11
**Descripción:** Interceptor que añade `Authorization: Bearer` a las peticiones a la API, `AuthGuard` por rol en las rutas privadas y menú que solo muestra las opciones permitidas. Manejo de 401 (cierre de sesión y redirección al login).
**Criterios de aceptación:**

- [ ] Las peticiones a la API llevan el token; las rutas públicas no lo requieren.
- [ ] Un USER que accede por URL a una página de ADMIN es redirigido.
- [ ] El menú de cada rol muestra solo sus opciones.
- [ ] Un 401 limpia la sesión y lleva al login.

#### T-13 · Cambio de contraseña (API + Web)

**Asignado:** Juan · **Prioridad:** Alta · **Etiquetas:** `api` `web` · **Est.:** 4 h · **Depende de:** T-11, T-12
**Descripción:** `PUT /api/auth/password` exige la contraseña actual y la nueva. Pantalla con Reactive Forms (confirmación de nueva contraseña).
**Criterios de aceptación:**

- [ ] Contraseña actual incorrecta → 400/401 con Problem Details.
- [ ] La nueva contraseña cumple la validación y se guarda hasheada.
- [ ] El formulario valida que nueva y confirmación coinciden.

### EPIC 3 — Transversal API

#### T-14 · Gestión unificada de errores con Problem Details

**Asignado:** Chema · **Prioridad:** Alta · **Etiquetas:** `api` · **Est.:** 3 h · **Depende de:** T-03
**Descripción:** `@RestControllerAdvice` que devuelva siempre `ProblemDetail` (RFC 7807/9457) y excepciones de dominio comunes (`NotFound`, `Conflict`, `BusinessRule`).
**Criterios de aceptación:**

- [ ] Validación (400, con lista de campos y mensajes), 401, 403, 404, 409 y 500 devuelven Problem Details.
- [ ] Ningún error expone trazas ni detalles internos.
- [ ] Las excepciones de dominio están documentadas para el resto del equipo.

### EPIC 4 — Tests y etiquetas

#### T-15 · Entidades Etiqueta, Test y TestPregunta

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `api` `db` · **Est.:** 2,5 h · **Depende de:** T-09
**Descripción:** Implementar `Etiqueta`, `Test` y `TestPregunta` con la relación N:M `Test`–`Etiqueta`, siempre en modo `LAZY`.
**Criterios de aceptación:**

- [ ] Mapeo y restricciones iguales a `Entidades.md`.
- [ ] Todas las asociaciones en `LAZY`.
- [ ] `Entidades.md` actualizado en la misma PR si algo cambia.

#### T-16 · CRUD de etiquetas (API + Web)

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `api` `web` · **Est.:** 4,5 h · **Depende de:** T-15, T-12
**Descripción:** Endpoints y pantalla de gestión de etiquetas (solo `ADMIN`). Listado de lectura para todos los usuarios autenticados.
**Criterios de aceptación:**

- [ ] Nombre único (sin distinguir mayúsculas); duplicado → 409.
- [ ] Solo `ADMIN` crea, edita o borra; `USER` solo lista.
- [ ] Pantalla con Reactive Forms y manejo de errores.

#### T-17 · API CRUD de tests con paginación y filtros

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `api` · **Est.:** 5 h · **Depende de:** T-15, T-14, T-11
**Descripción:** Alta, edición, consulta y borrado lógico de tests (solo `ADMIN` gestiona; `USER` consulta los activos). Listado paginado con filtro por nombre y etiqueta. Usar grafo de entidad para cargar etiquetas en el listado y otra estrategia en el detalle.
**Criterios de aceptación:**

- [ ] Devuelve DTOs, nunca entidades; listado con `Pageable`.
- [ ] El listado no genera el problema N+1 (verificado en el log SQL).
- [ ] Borrar un test lo marca como inactivo y deja de aparecer para los USER.
- [ ] Validación con Bean Validation y errores con Problem Details.

#### T-18 · Web: gestión de tests

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 6 h · **Depende de:** T-17, T-06, T-12
**Descripción:** Páginas de listado paginado con filtros y formulario de alta/edición con selección de etiquetas (solo `ADMIN`).
**Criterios de aceptación:**

- [ ] Listado con paginación y filtros conectado a la API.
- [ ] Formulario con Reactive Forms y errores del servidor mostrados.
- [ ] Rutas protegidas por `AuthGuard` (rol ADMIN).

#### T-19 · Asociar preguntas a un test con puntuación (API + Web)

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `api` `web` · **Est.:** 6 h · **Depende de:** T-17, T-21
**Descripción:** Añadir, quitar y reordenar preguntas de un test y fijar su puntuación dentro de ese test. Si el test ya tiene realizaciones, la composición queda bloqueada.
**Criterios de aceptación:**

- [ ] Puntuación mayor que 0; una pregunta no se repite dentro del mismo test.
- [ ] Modificar la composición de un test con realizaciones → 409 con Problem Details.
- [ ] La pantalla muestra la puntuación total del test.

### EPIC 5 — Preguntas y respuestas

#### T-20 · Entidades Pregunta y Respuesta

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `api` `db` · **Est.:** 3 h · **Depende de:** T-09
**Descripción:** Implementar `Pregunta` y `Respuesta` (1:N, cascada y `orphanRemoval`) con la validación de negocio: mínimo 2 respuestas y al menos 1 correcta.
**Criterios de aceptación:**

- [ ] Una pregunta sin respuesta correcta o con menos de 2 respuestas no se puede guardar.
- [ ] Una pregunta puede tener varias respuestas correctas.
- [ ] Asociaciones en `LAZY`.

#### T-21 · API CRUD de preguntas con respuestas

**Asignado:** Chema · **Prioridad:** Alta · **Etiquetas:** `api` · **Est.:** 5 h · **Depende de:** T-20, T-14, T-11
**Descripción:** CRUD de preguntas con sus respuestas en un único DTO (solo `ADMIN`). Listado paginado y detalle con grafo de entidad que cargue las respuestas en una consulta.
**Criterios de aceptación:**

- [ ] DTOs de entrada y salida separados; nunca se devuelve la entidad.
- [ ] Listado paginado y detalle sin N+1.
- [ ] No se puede borrar una pregunta asociada a un test (409).
- [ ] No se pueden eliminar respuestas de una pregunta que ya tiene respuestas registradas (409).

#### T-22 · Web: gestión de preguntas

**Asignado:** Chema · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 6 h · **Depende de:** T-21, T-07, T-12
**Descripción:** Listado paginado y formulario con `FormArray` para respuestas dinámicas (añadir, quitar, marcar correcta).
**Criterios de aceptación:**

- [ ] Reactive Forms con validación de mínimo 2 respuestas y al menos 1 correcta.
- [ ] Alta, edición y borrado funcionan contra la API y muestran los errores.

### EPIC 6 — Realización de tests

#### T-23 · Entidades RealizacionTest y RespuestaRealizacion

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `api` `db` · **Est.:** 3 h · **Depende de:** T-15, T-20
**Descripción:** Implementar `RealizacionTest`, `RespuestaRealizacion` y la tabla de selección `respuesta_seleccionada`, con el enum `EstadoRealizacion`.
**Criterios de aceptación:**

- [ ] Mapeo y restricciones iguales a `Entidades.md` (incluida la unicidad `realizacion`+`pregunta`).
- [ ] Asociaciones en `LAZY`.

#### T-24 · API: iniciar una realización

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `api` · **Est.:** 4 h · **Depende de:** T-23, T-17, T-19
**Descripción:** `POST /api/tests/{id}/realizaciones` crea una realización `EN_CURSO` y devuelve las preguntas y respuestas **sin** indicar cuáles son correctas. Si ya hay una `EN_CURSO` del mismo usuario y test, la devuelve.
**Criterios de aceptación:**

- [ ] El DTO de preguntas no contiene el campo `correcta`.
- [ ] No se puede iniciar un test inactivo o sin preguntas (409).
- [ ] Solo para usuarios autenticados.

#### T-25 · API: enviar respuestas y calcular resultado

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `api` · **Est.:** 5 h · **Depende de:** T-24
**Descripción:** `PUT /api/realizaciones/{id}/finalizar` recibe las respuestas seleccionadas, calcula la puntuación por pregunta y total, fija `FINALIZADA` y devuelve el resultado.
**Criterios de aceptación:**

- [x] Regla de corrección de `Entidades.md` (RN-09) implementada y probada con casos de respuesta única y múltiple.
- [x] Las preguntas sin responder puntúan 0 y se registran igualmente.
- [x] Solo el dueño de la realización puede finalizarla; una `FINALIZADA` no se puede reenviar (409).
- [x] Las puntuaciones obtenidas quedan guardadas.

#### T-26 · Web: catálogo de tests y pantalla de realización

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 6 h · **Depende de:** T-24, T-25, T-08, T-12
**Descripción:** Catálogo paginado con filtro por etiqueta y pantalla para responder (casillas, navegación entre preguntas, envío con confirmación).
**Criterios de aceptación:**

- [ ] Reactive Forms con la selección de cada pregunta.
- [ ] Se puede navegar entre preguntas y se avisa de las no respondidas antes de enviar.
- [ ] Tras enviar se navega al resultado.

#### T-27 · Resultado e historial de realizaciones (API + Web)

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `api` `web` · **Est.:** 5 h · **Depende de:** T-25, T-26
**Descripción:** Endpoint de detalle del resultado (con aciertos y respuestas correctas) y de historial paginado del usuario, más sus pantallas.
**Criterios de aceptación:**

- [x] Un usuario solo ve sus propias realizaciones (otro usuario → 404/403).
- [x] Historial paginado y detalle sin N+1 (grafo de entidad).
- [x] El detalle muestra respuestas elegidas, correctas y puntuación.

### EPIC 7 — Estadísticas

#### T-28 · API de estadísticas del usuario

**Asignado:** Juan · **Prioridad:** Alta · **Etiquetas:** `api` · **Est.:** 3,5 h · **Depende de:** T-25
**Descripción:** Endpoints con datos agregados del usuario: evolución de la nota por fecha, media por etiqueta y número de realizaciones por test.
**Criterios de aceptación:**

- [x] Consultas agregadas en repositorio (no se cargan todas las realizaciones en memoria).
- [x] Solo cuenta realizaciones `FINALIZADA` del usuario autenticado.
- [x] Respuestas en DTO.

#### T-29 · Web: estadísticas con librería de gráficos

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 5 h · **Depende de:** T-28, T-08
**Descripción:** Panel con al menos dos gráficos (evolución de notas y media por etiqueta). El equipo elige la librería (candidatas: `ngx-charts`, `ng2-charts`) y la documenta en el README.
**Criterios de aceptación:**

- [ ] Mínimo dos gráficos con datos reales de la API.
- [ ] Estado vacío cuando el usuario no tiene realizaciones.
- [ ] Librería elegida anotada en el README.

### EPIC 8 — Entornos, calidad y entrega

#### T-30 · Datos de prueba para el perfil dev

**Asignado:** Juan · **Prioridad:** Media · **Etiquetas:** `db` `api` · **Est.:** 3 h · **Depende de:** T-20, T-23
**Descripción:** Cargador de datos solo activo en `dev`: usuarios `admin` y `user` de prueba, etiquetas, preguntas, varios tests y realizaciones de ejemplo.
**Criterios de aceptación:**

- [ ] Al arrancar en `dev` hay datos suficientes para probar todas las pantallas.
- [ ] El cargador **no** se ejecuta en `prod`.
- [ ] Credenciales de prueba documentadas en el README.

#### T-31 · Verificación del perfil prod con PostgreSQL y admin inicial

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `devops` `db` · **Est.:** 3 h · **Depende de:** T-03, T-09
**Descripción:** Levantar PostgreSQL en local (por ejemplo con Docker), arrancar la API con el perfil `prod` y comprobar que parte de una base limpia y conserva los datos entre reinicios. Crear un mecanismo para el primer `ADMIN` en `prod` mediante variables de entorno.
**Criterios de aceptación:**

- [ ] `prod` arranca con base de datos vacía y sin datos de prueba.
- [ ] Los datos persisten tras reiniciar la API.
- [ ] Existe un `ADMIN` inicial creado desde variables de entorno (sin contraseña en el repo).
- [ ] Pasos documentados en el README.

#### T-32 · Tests de integración API (auth, roles, cálculo)

**Asignado:** Juan · **Prioridad:** Media · **Etiquetas:** `qa` `api` · **Est.:** 4 h · **Depende de:** T-11, T-25
**Descripción:** Tests de integración sobre registro, login, acceso por rol y cálculo del resultado.
**Criterios de aceptación:**

- [ ] Cubren 401, 403 y flujo feliz de autenticación.
- [ ] Cubren al menos un caso de pregunta de respuesta múltiple (todo o nada).
- [ ] Se ejecutan con `./mvnw test` en verde.

#### T-33 · README de arranque y entornos

**Asignado:** Chema · **Prioridad:** Media · **Etiquetas:** `docs` · **Est.:** 2,5 h · **Depende de:** T-31, T-04
**Descripción:** README con requisitos, arranque de `api` y `web` en `dev` y `prod`, variables de entorno, usuarios de prueba, enlace a Figma, librería de gráficos y estructura del repo.
**Criterios de aceptación:**

- [ ] Un compañero sin contexto levanta el proyecto siguiendo solo el README.

#### T-34 – T-37 · Exportar sesiones de IA a `/ia/<nombre>/`

**Asignados:** T-34 Juan · T-35 Fran · T-36 Chema · T-37 Marta · **Prioridad:** Alta · **Etiquetas:** `ia` `docs` · **Est.:** 0,5 h c/u · **Depende de:** —
**Descripción:** Cada miembro sube a su subcarpeta la exportación de la última conversación completa con su asistente de IA, nombrada `<tarea>_<fecha>` en `.md` o `.pdf` (por ejemplo `T-12_2026-12-17.md`). Recomendable ir subiendo exportaciones durante el proyecto, no solo al final.
**Criterios de aceptación:**

- [ ] Hay al menos una exportación por miembro en su carpeta.
- [ ] Nombres con el patrón acordado.
- [ ] Sin secretos ni credenciales en los textos exportados.

#### T-38 · Congelación, verificación final y tag `v1.0`

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `devops` `qa` · **Est.:** 1,5 h · **Depende de:** todas las tarjetas Alta
**Descripción:** El mar 22-12 a las 18:00 se congela `develop`. Se abre la PR `develop` → `main`, el equipo hace la verificación final y se crea el tag `v1.0` sobre el commit de `main` que se entrega.
**Criterios de aceptación:**

- [ ] `main` arranca limpio en `dev` y `prod`; el front compila en producción.
- [ ] Checklist de la sección 7 de `Intrucciones_equipo.md` completada.
- [ ] Tag `v1.0` creado y subido al remoto **antes de las 11:00 del 23-12-2026**.

### EPIC 9 — Extras opcionales (solo si el núcleo va en plazo)

#### T-39 · Brainstorming de funcionalidades extra

**Asignado:** Fran · **Prioridad:** Baja · **Etiquetas:** `docs` · **Est.:** 1 h · **Depende de:** —
**Descripción:** Sesión de equipo, apoyada en la IA que prefiráis, para analizar apps similares y proponer funcionalidades que destaquen. Se recogen en una sección «Ideas» del README, y la sesión se incluye en `/ia`.
**Criterios de aceptación:**

- [ ] Lista priorizada de ideas con una línea de justificación cada una.

#### T-40 · Extra: barajar preguntas y respuestas al realizar

**Asignado:** Fran · **Prioridad:** Baja · **Etiquetas:** `api` `web` · **Est.:** 3 h · **Depende de:** T-24, T-26
**Criterios de aceptación:**

- [ ] El usuario puede activar orden aleatorio al iniciar y el resultado se calcula igual.

#### T-41 · Extra: repetir solo las preguntas falladas

**Asignado:** Marta · **Prioridad:** Baja · **Etiquetas:** `api` `web` · **Est.:** 4 h · **Depende de:** T-27
**Criterios de aceptación:**

- [ ] Desde un resultado se puede iniciar un repaso con las preguntas falladas, sin alterar las estadísticas del test original.

#### T-42 · ~~Extra: CI con GitHub Actions~~ (descartada)

> **Descartada:** la tarea ya no es necesaria y no se implementa.

**Asignado:** Fran · **Prioridad:** Baja · **Etiquetas:** `devops` `qa` · **Est.:** 2,5 h · **Depende de:** T-03, T-04
**Criterios de aceptación:**

- [ ] Cada PR ejecuta build y tests de `api` y build de `web`; el resultado aparece en la PR.

### EPIC 10 — Incidencias detectadas al testear `develop` (18-12-2026)

#### T-43 · API: endpoint para iniciar una realización (pendiente de T-24)

**Asignado:** Marta · **Prioridad:** Alta · **Etiquetas:** `api` · **Est.:** 4 h · **Depende de:** T-23, T-17, T-19
**Descripción:** Detectado al testear `develop`: la API no tiene `POST /api/tests/{id}/realizaciones` y la web lo necesita. Es el mismo alcance que T-24 (si se hace aquí, cerrar T-24 como duplicada o viceversa).
**Criterios de aceptación:**

- [ ] Existe el endpoint y devuelve preguntas y respuestas sin el campo `correcta` (RN-11).
- [ ] Reutiliza la realización `EN_CURSO` del usuario para ese test (RN-10); 409 si el test está inactivo o vacío.
- [ ] Test de integración que cubre los tres casos.

#### T-43b · Web: página de inicio pública y flujo entre vistas

**Asignado:** Fran · **Prioridad:** Media · **Etiquetas:** `web` · **Est.:** 2 h · **Depende de:** —
**Descripción:** La issue #80 se creó con el mismo ID que la T-43 de la API (#82); se anota como T-43b para distinguirlas.
**Criterios de aceptación:**

- [x] La aplicación arranca en una página genérica pública (`/`) con la estética del resto de vistas y un botón de **Iniciar sesión** (más acceso al registro).
- [x] Con sesión iniciada, `/` muestra el inicio del usuario o el resumen del administrador.
- [x] Con sesión iniciada, `/login` y `/registro` redirigen a `/`.
- [x] Al cerrar sesión se vuelve a la página de inicio pública.
- [x] Las rutas desconocidas redirigen a `/`.

#### T-44 · Web: quitar el mock de inicio de realización

**Asignado:** Chema · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 1,5 h · **Depende de:** T-43
**Descripción:** `USAR_MOCK_INICIAR = true` en `realizacion.service.ts`: iniciar un test muestra datos de ejemplo (id -1) y finalizar no guarda nada, así que historial y estadísticas no reciben realizaciones desde la interfaz.
**Criterios de aceptación:**

- [ ] Eliminados `realizacion.mock.ts`, `USAR_MOCK_INICIAR` y sus usos.
- [ ] Flujo catálogo → realizar → finalizar → resultado probado contra la API real.
- [ ] El resultado aparece en historial y estadísticas.

#### T-45 · API: permitir varias respuestas correctas en una pregunta

**Asignado:** Chema · **Prioridad:** Alta · **Etiquetas:** `api` · **Est.:** 1 h · **Depende de:** —
**Descripción:** `PreguntaService.validarReglasRespuestas` exige exactamente 1 correcta; RN-05 dice «al menos 1» y los datos de prueba incluyen preguntas de respuesta múltiple. Crear o editar una con varias correctas devuelve 422.
**Criterios de aceptación:**

- [ ] Se acepta ≥ 1 correcta; con 0 correctas sigue devolviendo 422.
- [ ] Mensaje de error acorde a RN-05.

#### T-46 · QA: arreglar tests de PreguntaIntegracionTest y cubrir RN-05

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `qa` `api` · **Est.:** 1,5 h · **Depende de:** T-45
**Descripción:** Fallan `crearConVariasCorrectasDevuelve201` y `actualizarModificaAnadeYElimina` (esperan 201/200, reciben 422) por el problema de T-45.
**Criterios de aceptación:**

- [ ] `mvnw test` pasa completo (115 tests).
- [ ] Hay tests para 0, 1 y varias correctas.

#### T-47 · Web: recarga de una realización en curso

**Asignado:** Marta · **Prioridad:** Media · **Etiquetas:** `web` `api` · **Est.:** 2 h · **Depende de:** T-43
**Descripción:** `RealizacionService.obtener()` llama a `GET /realizaciones/{id}`, que devuelve el resultado final y no una realización en curso; recargar `realizaciones/:id` no recibe lo esperado.
**Criterios de aceptación:**

- [ ] Recargar la página de un test en curso lo reanuda o redirige con un mensaje claro.
- [ ] Eliminado el TODO de `obtener()`.

#### T-48 · Web: revisar el menú (estadísticas, iconos y duplicados)

**Asignado:** Chema · **Prioridad:** Baja · **Etiquetas:** `web` `diseño` · **Est.:** 1,5 h · **Depende de:** —
**Descripción:** `/estadisticas` no está en el menú de ningún rol, el ADMIN usa el icono `users` en «Cambiar contraseña» y el USER tiene «Catálogo» y «Tests de práctica» con contenido parecido.
**Criterios de aceptación:**

- [ ] «Estadísticas» accesible desde el menú del USER.
- [ ] Iconos coherentes con Figma.
- [ ] Decidido y aplicado qué hacer con el duplicado Catálogo/Tests.

#### T-49 · Limpieza de avisos de build y de la API

**Asignado:** Fran · **Prioridad:** Baja · **Etiquetas:** `api` `web` · **Est.:** 1,5 h · **Depende de:** —
**Descripción:** Bundle inicial de 661 kB (presupuesto 500 kB), `landing-page.css` supera 4 kB, `@Valid` sobre `List` en `PreguntaRequest` deprecado y aviso de serializar `PageImpl`. Revisar también la URL de ejemplo de `environment.prod.ts` y `adminGuard` sin uso.
**Criterios de aceptación:**

- [ ] `ng build` sin avisos de presupuesto o presupuesto justificado.
- [ ] Sin avisos `HV000271` ni de `PageImpl` al arrancar la API.

#### T-50 · Web: mostrar aciertos y fallos al entregar un test

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 2 h · **Depende de:** —
**Descripción:** Tras entregar, `realizaciones/:id/resultado` (`resultado-realizacion-page.ts`) es una pantalla provisional que solo muestra la puntuación y «Volver al catálogo». El detalle por pregunta ya existe en `resultado-page` (`/historial/:id`).
**Criterios de aceptación:**

- [ ] Al entregar se muestran las preguntas acertadas y falladas (con respuestas elegidas y correctas).
- [ ] Reutilizar `ResultadoPage` en lugar de mantener dos pantallas; eliminar la provisional.
- [ ] Enlaces a «Repasar falladas» y «Volver al catálogo/historial».

#### T-51 · Web: el historial no se actualiza al finalizar un test

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 1,5 h · **Depende de:** —
**Descripción:** Tras finalizar un test, el historial de realizaciones (`/historial`) no refleja la nueva realización. Por el código el componente vuelve a pedir `GET /api/realizaciones` en cada visita, así que hay que localizar la causa real (ver también T-52; la pantalla de resultado provisional no lleva al historial).
**Criterios de aceptación:**

- [ ] Tras entregar un test aparece enseguida en el historial, con su estado y puntuación.
- [ ] Causa documentada en el PR y cubierta con un test.

#### T-52 · Web: «Tests realizados» del inicio no se actualiza ni distingue finalizados

**Asignado:** Fran · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 1,5 h · **Depende de:** —
**Descripción:** En el inicio del USER, «Tests realizados» (`home-page.ts`) usa `historial(0, 1).page.totalElements`, que cuenta todas las realizaciones, incluidas las `EN_CURSO`, y no se actualiza al completar uno nuevo.
**Criterios de aceptación:**

- [x] Cuenta solo realizaciones `FINALIZADA` (filtro en API o endpoint de resumen).
- [x] Se actualiza al volver al inicio tras entregar un test.

#### T-53 · Web: «Ver tests» del inicio debe llevar directamente al test

**Asignado:** Chema · **Prioridad:** Media · **Etiquetas:** `web` `diseño` · **Est.:** 1,5 h · **Depende de:** —
**Descripción:** En el inicio del USER, cada tarjeta de «Elige un test» tiene el botón «Ver tests →» con `routerLink="/catalogo"` (`home-page.html`), por lo que lleva al catálogo y no al test elegido.
**Criterios de aceptación:**

- [x] Cada tarjeta inicia/continúa su test (`RealizacionService.iniciar`) y abre `realizaciones/:id`, como en el catálogo.
- [x] El texto del botón refleja la acción («Empezar» / «Continuar»).

#### T-54 · Web: unificar el color de los botones «Ver tests» (#F08A30)

**Asignado:** Chema · **Prioridad:** Baja · **Etiquetas:** `web` `diseño` · **Est.:** 1 h · **Depende de:** —
**Descripción:** En el inicio solo el primer botón es naranja (`i === 0 ? btn-aula : btn-aula-claro`). Además `--aula-naranja` es `#ff9b45` y `#F08A30` solo se aplica en hover. Los botones «Ver tests» de inicio e historial deben ser iguales.
**Criterios de aceptación:**

- [ ] Todos los botones «Ver tests» usan el mismo estilo con fondo `#F08A30`.
- [ ] Valor definido como variable en `styles.css`, coherente con Figma.

#### T-55 · Web (opcional): mejorar la vista principal

**Asignado:** Juan · **Prioridad:** Baja · **Etiquetas:** `web` `diseño` · **Est.:** 2 h · **Depende de:** —
**Descripción:** Opcional. Mejorar la vista principal (inicio del USER y página de entrada pública): jerarquía visual, espaciado y llamadas a la acción, siguiendo Figma. Coordinar con T-53 y T-54, que tocan `home-page.html`.
**Criterios de aceptación:**

- [ ] Propuesta revisada por el equipo y aplicada sin romper accesibilidad ni responsive.

#### T-56 · Web: los tests de práctica no son accesibles desde su listado

**Asignado:** Marta · **Prioridad:** Media · **Etiquetas:** `web` · **Est.:** 2 h · **Depende de:** —
**Descripción:** «Tests de práctica» (`/tests`) lista todos los tests al USER pero las filas no tienen enlace ni botón: solo el ADMIN tiene acciones (`tests-page.html`). Para empezar hay que ir al catálogo.
**Criterios de aceptación:**

- [x] El USER puede empezar/continuar un test desde la lista de todos los tests de práctica.
- [x] Comportamiento coherente con el catálogo (RN-10).

#### T-57 · Extra: indicar en cuántos tests aparece cada pregunta

**Asignado:** Juan · **Prioridad:** Baja · **Etiquetas:** `api` `web` · **Est.:** 2 h · **Depende de:** —
**Descripción:** Extra para el ADMIN: mostrar en cuántos tests aparece cada pregunta (`PreguntaResponse` no lo incluye hoy).
**Criterios de aceptación:**

- [x] La API devuelve el número de tests por pregunta sin N+1.
- [x] Se muestra en el listado de preguntas y en el banco de preguntas de un test.

#### T-58 · Web: el banco de preguntas de un test usa datos mock

**Asignado:** Juan · **Prioridad:** Alta · **Etiquetas:** `web` · **Est.:** 1,5 h · **Depende de:** —
**Descripción:** `TestComposicionService.listarPreguntasDisponibles()` devuelve `PREGUNTAS_MOCK` (TODO T-19). Por eso las preguntas nuevas no aparecen en el banco al añadir preguntas a un test.
**Criterios de aceptación:**

- [x] El banco se carga de `GET /api/preguntas` y quita el mock.
- [x] Una pregunta recién creada aparece en el banco; búsqueda y paginación funcionan con muchas preguntas.

#### T-59 · Más datos de prueba para probar paginación y filtros

**Asignado:** Juan · **Prioridad:** Media · **Etiquetas:** `api` `db` · **Est.:** 1,5 h · **Depende de:** —
**Descripción:** `DatosPruebaDev` carga 6 tests y 15 preguntas; con páginas de 10 apenas se ve la paginación y los filtros por etiqueta/estado quedan sin probar.
**Criterios de aceptación:**

- [x] Más de 25 tests (publicados y borradores) con etiquetas variadas, y más de 40 preguntas.
- [x] Varias realizaciones de `user` y `maria` para probar historial paginado y estadísticas.
- [x] Sigue siendo idempotente y no afecta a los tests de integración.

#### T-60 · Web: que solo haga scroll el contenedor de contenido (aside y footer fijos)

**Asignado:** Marta · **Prioridad:** Media · **Etiquetas:** `web` `diseño` · **Est.:** — · **Depende de:** —
**Descripción:** Ahora scrollea la página entera, de modo que el aside y el footer se desplazan con el contenido. El layout debe ocupar toda la altura de la ventana (`100dvh`) sin scroll global: solo el contenedor de contenido principal tiene scroll (`overflow-y: auto`), y el aside y el footer permanecen siempre en su sitio.
**Criterios de aceptación:**

- [x] La página (`body`/`html`) no muestra scroll vertical en ninguna vista.
- [x] Solo el contenedor de contenido principal hace scroll cuando el contenido excede la altura disponible.
- [x] El aside y el footer se mantienen siempre visibles y fijos en su posición.
- [x] Funciona en todas las vistas y en resoluciones de escritorio y móvil.

#### T-61 · Web: estadísticas del historial en cada test del catálogo

**Asignado:** Chema · **Prioridad:** Media · **Etiquetas:** `api` `web` · **Est.:** — · **Depende de:** —
**Descripción:** En el catálogo de tests, cada test debe mostrar información basada en el historial de realizaciones del usuario: cuántas veces lo ha hecho, su nota media y otros datos útiles. Si el usuario no ha hecho nunca el test, se muestra un estado vacío ("Aún no lo has realizado"). Número de veces que el usuario ha realizado el test. Nota media de sus intentos. Mejor y última nota (con fecha del último intento). Evolución (tendencia respecto al intento anterior), tiempo medio empleado y porcentaje de aciertos.
**Criterios de aceptación:**

- [x] Cada tarjeta/fila del catálogo muestra intentos y nota media calculados a partir del historial real (no mock).
- [x] Se muestra información adicional por test (mejor nota, última nota y fecha, tiempo medio).
- [x] La API expone estos datos (endpoint nuevo o ampliando el del catálogo) sin hacer una petición por test.
- [x] Un test sin intentos muestra un estado vacío correcto.
- [x] Los datos coinciden con los de la pantalla de historial/estadísticas.

#### T-62 · Extra: desmarcar la respuesta seleccionada de una pregunta

**Asignado:** Fran · **Prioridad:** Media · **Etiquetas:** `web` · **Est.:** 2 h · **Depende de:** T-26
**Descripción:** Idea del equipo. Al realizar un test, poder quitar la selección de una pregunta concreta (no del test entero), por si el usuario prefiere no contestarla. Con un botón «Limpiar respuesta» que aparece cuando hay alguna opción marcada, y que sirve también en preguntas de varias respuestas.
**Criterios de aceptación:**

- [ ] En cada pregunta con respuestas marcadas hay un botón para limpiar la selección de esa pregunta, sin afectar a las demás.
- [ ] Una pregunta sin respuesta cuenta como en blanco al corregir, y no como fallada.
- [ ] Si la realización se guarda o se recarga (T-47), la pregunta limpiada queda sin respuesta.

#### T-63 · Extra: modo simulacro con cronómetro o modo práctica

**Asignado:** Chema · **Prioridad:** Media · **Etiquetas:** `api` `web` · **Est.:** 6 h · **Depende de:** T-24, T-26, T-40
**Descripción:** Idea del equipo. Antes de iniciar un test se pregunta si se quiere en **modo simulacro** (con cronómetro y tiempo límite) o en **modo práctica** (se muestra si la respuesta es correcta al momento). En simulacro, al agotarse el tiempo la realización se entrega automáticamente con lo respondido.
**Criterios de aceptación:**

- [ ] Al iniciar un test aparece la elección entre simulacro y práctica.
- [ ] En simulacro se ve el cronómetro con cuenta atrás, y al llegar a cero se entrega la realización con las respuestas dadas.
- [ ] En práctica, al responder una pregunta se muestra al momento si es correcta y cuál era la respuesta.
- [ ] El modo y el tiempo utilizado quedan guardados en la realización y se ven en el resultado y en el historial.
- [ ] La nota se calcula igual en ambos modos.

#### T-64 · Extra: test con todas mis preguntas falladas o en blanco

**Asignado:** Marta · **Prioridad:** Media · **Etiquetas:** `api` `web` · **Est.:** 5 h · **Depende de:** T-41
**Descripción:** Idea del equipo. Generar un test con todas las preguntas que el usuario ha fallado o dejado en blanco en **todos** sus tests, no solo en uno (la T-41 repasa solo las de un resultado). Reutiliza el repaso de la T-41 sin alterar las estadísticas de los tests originales.
**Criterios de aceptación:**

- [ ] Hay una acción para iniciar el test con todas las falladas o en blanco del usuario, sin repetir preguntas.
- [ ] Si el usuario no tiene ninguna, se muestra un estado vacío en lugar de iniciar un test vacío.
- [ ] No altera las estadísticas ni el historial de los tests originales.
- [ ] Las preguntas de tests no publicados no aparecen.

---

### EPIC 11 — Mejoras finales (21-12-2026)

#### T-65 · Web: filtrar preguntas del administrador

**Asignado:** Fran · **Etiquetas:** `api` `web` · **Issue:** #151
**Descripción:** Buscar preguntas por enunciado y fechas y ordenarlas por número de tests asociados.

#### T-66 · Web: quitar la sección Historial del administrador

**Asignado:** Fran · **Etiquetas:** `web` · **Issue:** #152
**Descripción:** El administrador no realiza tests: se quita «Historial» de su menú y las rutas quedan para `USER`.

#### T-67 · API: ordenación inválida

**Asignado:** Fran · **Etiquetas:** `api` · **Issue:** #155
**Descripción:** Un `sort` por una propiedad inexistente devuelve 400 con Problem Details en lugar de 500.

#### T-68 · Web: búsqueda dinámica

**Asignado:** Marta · **Etiquetas:** `web` · **Issue:** #125
**Descripción:** Búsqueda que filtra mientras se escribe, sin necesidad de pulsar un botón.

---

## 5. Cobertura de requisitos del PDF

| Requisito del PDF                                             | Tarjetas                                             |
| ------------------------------------------------------------- | ---------------------------------------------------- |
| API REST con DTO (nunca entidades)                            | Todas las `api` (regla en `Intrucciones_equipo.md`) |
| Seguridad JWT, roles USER y ADMIN                             | T-09, T-11                                           |
| Registro, login y cambio de contraseña                        | T-10, T-11, T-13                                     |
| Bean Validation                                               | Todas las `api`                                      |
| Problem Details                                               | T-14                                                 |
| LAZY, grafos de entidad y paginación                          | T-15, T-17, T-20, T-21, T-27                         |
| Entornos dev y prod (datos de prueba / BD limpia persistente) | T-03, T-30, T-31                                     |
| Prototipado en Figma                                          | T-05 – T-08                                          |
| Angular: pages, components, services, interceptores           | T-04, T-12 y todas las `web`                         |
| Login (todos) y registro (USER), pantallas privadas           | T-10, T-11 y resto de `web`                          |
| Menús y acceso por rol con AuthGuard                          | T-12                                                 |
| Reactive Forms                                                | Todas las `web` con formulario                       |
| Environments Angular, interceptor JWT                         | T-04, T-12                                           |
| Gráficos con estadísticas del usuario                         | T-28, T-29                                           |
| Team Leader, reparto vertical, Kanban con WIP                 | Cabecera, T-02, tabla de carga                       |
| Flujo issue → rama → PR, rama protegida con 2 aprobaciones    | T-02                                                 |
| Carpeta `ia` por miembro con exportaciones `tarea_fecha`      | T-34 – T-37                                          |
| Entrega: commit con tag `v1.0` antes del 23-12-2026 11:00     | T-38                                                 |
