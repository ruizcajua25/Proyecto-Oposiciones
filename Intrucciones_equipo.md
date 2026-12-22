# Intrucciones_equipo.md — Guía de trabajo y convenciones

Equipo: **Juan** (Team Leader), **Fran**, **Chema** y **Marta**.
Entrega `v1.0`: tag en `main` **antes de las 11:00 del 23-12-2026** (objetivo interno: 10:00).

## 1. Principios

1. **Reparto vertical:** cada uno implementa sus funcionalidades completas (BD, endpoint, validación, servicio y pantalla). Nadie se especializa en frontend o backend.
2. **Una tarjeta = una issue = una rama = una PR.**
3. **Todo entra por PR** y con 2 aprobaciones. No hay pushes directos a `develop` ni a `main`.
4. **Entender lo que se sube:** el código generado con IA se revisa y se entiende antes de la PR. En cualquier momento los profesores pueden preguntar por cualquier bloque que hayáis añadido.
5. **Team Leader (Juan):** interlocutor con los profesores, desbloquea tarjetas y vigila el calendario. No es un cuello de botella: sus PR las revisan los demás igual que cualquier otra.

## 2. Estructura del repositorio

```
/
├── api/            # Spring Boot (Java 25)
├── web/            # Angular 22
├── ia/             # exportaciones de IA: ia_juan, ia_fran_borrero, ia_chema, ia_MartaMelguizo
├── .claude/        # skill /run para levantar el proyecto
├── AGENTS.md       # contexto para los asistentes de IA (CLAUDE.md lo importa)
├── Kanban.md
├── Entidades.md
├── Intrucciones_equipo.md
└── README.md
```

El código vive solo en `/api` y `/web`.

## 3. Flujo de ramas en Git

| Rama                             | Uso                                              | Reglas                                                                          |
| -------------------------------- | ------------------------------------------------ | ------------------------------------------------------------------------------- |
| `main`                           | Entrega. Solo recibe el merge final de `develop` | PR con 2 aprobaciones por norma del equipo (GitHub no la protege); aquí se crea el tag `v1.0` |
| `develop`                        | Integración diaria                               | Protegida; PR con **2 aprobaciones mínimas**; el autor no cuenta como aprobador |
| `feature/<id-tarea>-descripcion` | Trabajo nuevo                                    | Parte de `develop`; se integra siempre con PR contra `develop`                  |
| `fix/<id-tarea>-descripcion`     | Corrección de errores                            | Igual que `feature`                                                             |

Ejemplos: `feature/T-13-cambio-contrasena`, `fix/T-46-tests-pregunta-multiples-correctas`.

En la práctica también se usaron ramas creadas desde la issue de GitHub (`151-filtros-preguntas-admin`, `t-24-iniciar-una-realización`) y prefijos `docs/` y `chore/`.

**Frecuencia de sincronización**

- Al empezar la jornada y antes de abrir una PR: `git fetch` y actualizar tu rama con `develop`.
- Ramas de vida corta: **una tarjeta no debería durar más de 1 día de trabajo**.
- Push de tu rama al menos al terminar cada sesión de trabajo.
- **Merge a `develop`:** por PR, con merge commit (GitHub también admite squash y rebase). **`develop` → `main`:** merge commit en la entrega.

## 4. Convención de commits (Conventional Commits)

Formato: `tipo(ámbito): descripción en imperativo (T-xx)`

| Tipo       | Uso                                           |
| ---------- | --------------------------------------------- |
| `feat`     | Funcionalidad nueva                           |
| `fix`      | Corrección de un error                        |
| `docs`     | Documentación (README, `ENTIDADES.md`, `/ia`) |
| `refactor` | Cambio interno sin alterar comportamiento     |
| `test`     | Añadir o corregir tests                       |
| `chore`    | Configuración, dependencias, build            |
| `ci`       | Integración continua                          |
| `style`    | Formato sin cambio de lógica                  |

Ámbitos: `api`, `web`, `db`, `docs`, `ci`, `ia`.

Ejemplos:

```
feat(api): añadir endpoint de registro de usuarios (T-10)
feat(web): crear formulario reactivo de login (T-11)
fix(api): corregir N+1 en el listado de tests (T-17)
docs(ia): subir sesión de IA de Chema (T-36)
fix: devolver 400 ante una ordenación inválida (#155)
```

- No se añaden líneas de atribución a asistentes de IA en commits ni en PR.
- Un commit = un cambio lógico. Nada de «cambios varios» ni «wip» en lo que llega a la PR.
- Se cita el ID de la tarjeta o el número de la issue. Si el cambio toca `api` y `web` a la vez, se prefiere un commit por capa.

## 5. Uso del Kanban

**Cuándo se mueve una tarjeta**

| De → A                        | Condición                                                                  |
| ----------------------------- | -------------------------------------------------------------------------- |
| `Por hacer` → `En progreso`   | Has creado la rama, te la has asignado y respetas el WIP                   |
| `En progreso` → `En revisión` | Has abierto la PR, el autochecklist está completo y hay hueco en revisión  |
| `En revisión` → `En progreso` | La PR recibe cambios solicitados                                           |
| `En revisión` → `Terminado`   | La PR está fusionada en `develop` y los criterios de aceptación se cumplen |

**Límites WIP**

- `En progreso`: máximo **2 por persona** (8 en total).
- `En revisión`: máximo **2 en total**. Si está llena, no abres PR nueva: revisa una de las pendientes. **Revisar tiene prioridad sobre empezar.**

**Referencias**

- Título de la issue y de la PR: `[T-xx] Título de la tarjeta`.
- En la descripción de la PR: `Closes #<número de issue>` para cerrar la issue automáticamente al fusionar.
- En los commits, el ID `T-xx` en el mensaje; en la PR, el enlace a la issue.
- Si surge trabajo nuevo, se crea una issue y se pide al Team Leader que la priorice; no se trabaja sin tarjeta.
- Sincronización diaria de 10 minutos (qué hice, qué haré, qué me bloquea).

## 6. Pull Requests y revisión de código

**Checklist del autor antes de pedir revisión**

- [ ] Rama actualizada con `develop` y sin conflictos.
- [ ] Compila y pasan las pruebas: `./mvnw test` (`api`) y/o `ng build` y `ng test` (`web`).
- [ ] Cumple todos los criterios de aceptación de la tarjeta.
- [ ] La API devuelve DTOs (nunca entidades) y valida entradas con Bean Validation.
- [ ] Errores gestionados con Problem Details; sin `catch` que oculte excepciones.
- [ ] Asociaciones en `LAZY` y sin N+1 en las consultas nuevas.
- [ ] Los formularios Angular usan Reactive Forms.
- [ ] Rutas y endpoints protegidos por rol cuando corresponde.
- [ ] Sin secretos, credenciales, `console.log`/`System.out` ni código comentado.
- [ ] `Entidades.md` y README actualizados si procede.
- [ ] La PR es pequeña y se limita a una tarjeta.

**Reglas de revisión**

- Mínimo **2 aprobaciones** de miembros distintos del autor para fusionar.
- Objetivo: responder a una PR en **4 horas laborables**.
- El revisor comprueba criterios de aceptación, el checklist, legibilidad y nombres, y **prueba el cambio** en local si toca lógica o pantalla.
- Comentarios concretos y respetuosos. Distinguid «bloqueante» de «sugerencia».
- El autor resuelve los comentarios, no el revisor. No se fusiona sin resolver todos los bloqueantes. Un push nuevo anula las aprobaciones anteriores y el último push lo debe aprobar otra persona.
- Fusiona el autor cuando haya 2 aprobaciones y la rama esté al día.
- **Definición de «terminado»:** fusionada en `develop`, criterios cumplidos y tarjeta movida a `Terminado`.

## 7. Normas de código

**Backend (`/api`)**

- Paquetes por funcionalidad: `usuario`, `etiqueta`, `test`, `pregunta`, `realizacion`, `estadistica`, `health`, más `common` (errores), `security` y `config`. Dentro de cada funcionalidad: `controller`, `service`, `repository`, `domain`, `dto`.
- Nombres de dominio en español (igual que `Entidades.md`) y sufijos técnicos en inglés (`TestController`, `PreguntaService`).
- Controladores finos, lógica en servicios, DTO en la frontera.
- Entradas validadas con anotaciones Bean Validation; errores siempre como `ProblemDetail` mediante el manejador común.
- Listados con `Pageable`; consultas con `@EntityGraph` o consultas propias; comprobar el log SQL para evitar N+1.
- Perfiles: `dev` (H2 en memoria y datos de prueba) y `prod` (PostgreSQL persistente y base limpia). Los secretos solo en variables de entorno.

**Frontend (`/web`)**

- Estructura: `core/` (interceptores, guards, autenticación), `shared/` (modelos y utilidades), `pages/<vista>`, `components/`, `services/`.
- Ficheros y carpetas en `kebab-case`; clases en `PascalCase`.
- Formularios con Reactive Forms; llamadas HTTP solo desde servicios; URL de la API solo desde `environment`.
- Rutas privadas protegidas con `AuthGuard` por rol; el token lo añade el interceptor.

**Evitar conflictos y duplicidades**

- Antes de crear un servicio, DTO, utilidad o componente, busca en `common/` y `shared/`.
- Los ficheros compartidos (`pom.xml`, `app.routes.ts`, configuración de seguridad, `application-*.yml`) se tocan con cambios pequeños y se avisa por el chat del grupo. Nada de reformatear ficheros enteros.
- Cada uno trabaja en los ficheros de su funcionalidad. Si necesitas cambiar algo de otra, coméntalo con su responsable.
- Se commitea el fichero de bloqueo de dependencias; no se suben `target/`, `node_modules/`, `.env` ni ficheros del IDE.
- Orden de dependencias: entidad → API → web de cada funcionalidad. Si dependes de una tarjeta de otro, pregunta su estado antes de empezar.

## 8. Documentación

- `README.md`: funcionalidades, arranque en `dev` y `prod`, variables de entorno, usuarios de prueba, API, Figma y librería de gráficos.
- `Entidades.md`: se actualiza en la misma PR que cambia el modelo.
- Comentarios solo donde el _porqué_ no sea evidente.
- Decisiones de equipo (librerías, convenciones nuevas) se anotan en el README o en esta guía mediante una PR.

## 9. Uso de IA generativa

- Está permitido y recomendado en todas las fases (análisis, diseño, implementación).
- Cada miembro sube sus conversaciones con el asistente a su carpeta (`ia/ia_juan/`, `ia/ia_fran_borrero/`, `ia/ia_chema/`, `ia/ia_MartaMelguizo/`), en `.md` o `.pdf`, con la fecha y el tema o la tarea en el nombre (tarjetas T-34 a T-37).
- No se pega en la IA ni se exporta información sensible (contraseñas, secretos, datos personales).
- El código generado se lee, se prueba y se entiende antes de subirlo.

## 10. Calendario y entrega

| Fecha                       | Objetivo                                                          |
| --------------------------- | ----------------------------------------------------------------- |
| lun 14 – mar 15 dic         | H0 Fundación                                                      |
| 15 – 17 dic                 | H1 Núcleo API                                                     |
| 17 – 19 dic                 | H2 Flujo completo                                                 |
| 19 – 21 dic                 | H3 Cierre funcional (el fin de semana es colchón, sin obligación) |
| **mar 22 dic, 18:00**       | _Feature freeze_: solo correcciones                               |
| **mié 23 dic, hasta 10:00** | Verificación final y tag `v1.0`                                   |
| **mié 23 dic, 11:00**       | Límite de entrega                                                 |

**Checklist de entrega (T-38)**

A 22-12-2026 `main` solo tiene la documentación inicial: la PR `develop` → `main` y el tag `v1.0` están pendientes.

Verificación previa del 22-12-2026 sobre `develop` (`fdb47a6`), desde un clon limpio. Hay que repetirla en `main` antes de crear el tag:

- `npm ci` y la compilación de producción de la web terminan sin errores.
- `dev` arranca con los datos de prueba, y `prod` con una base PostgreSQL vacía y su administrador inicial. Al reiniciar `prod` se conservan los datos.
- El flujo completo de la API funciona en los dos perfiles.
- Pendiente: `./mvnw test` da 142 de 143. Falla `ordenacionInvalidaEnPreguntasDevuelve400` (ordenar `/api/preguntas` por un campo inexistente devuelve 500 en vez de 400).
- Pendiente: `ia/ia_juan/` no contiene ninguna exportación.

- [ ] Todas las tarjetas `Alta` en `Terminado`.
- [ ] PR `develop` → `main` con 2 aprobaciones, fusionada.
- [ ] `main` arranca desde cero en `dev` (H2) y en `prod` (PostgreSQL con base limpia y admin inicial).
- [ ] `ng build --configuration production` compila.
- [ ] Login con ambos roles y flujo completo: crear pregunta → crear test → realizarlo → ver resultado y estadísticas.
- [ ] README completo y carpeta `ia/` con una exportación por miembro.
- [ ] Tag `v1.0` creado sobre el commit de `main` y **subido al remoto** (`git push origin v1.0`) antes de las 11:00.
