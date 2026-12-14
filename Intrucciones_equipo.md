# INSTRUCCIONES_EQUIPO.md — Guía de trabajo y convenciones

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
├── api/            # Spring Boot (Java)
├── web/            # Angular
├── ia/             # exportaciones de IA: ia/juan, ia/fran, ia/chema, ia/marta
├── KANBAN.md
├── ENTIDADES.md
├── INSTRUCCIONES_EQUIPO.md
└── README.md
```

El código vive solo en `/api` y `/web`.

## 3. Flujo de ramas en Git

| Rama                             | Uso                                              | Reglas                                                                          |
| -------------------------------- | ------------------------------------------------ | ------------------------------------------------------------------------------- |
| `main`                           | Entrega. Solo recibe el merge final de `develop` | Protegida; PR con 2 aprobaciones; aquí se crea el tag `v1.0`                    |
| `develop`                        | Integración diaria                               | Protegida; PR con **2 aprobaciones mínimas**; el autor no cuenta como aprobador |
| `feature/<id-tarea>-descripcion` | Trabajo nuevo                                    | Parte de `develop`; se integra siempre con PR contra `develop`                  |
| `fix/<id-tarea>-descripcion`     | Corrección de errores                            | Igual que `feature`                                                             |

Ejemplos: `feature/T-10-registro-usuarios`, `fix/T-17-paginacion-tests`.

**Frecuencia de sincronización**

- Al empezar la jornada y antes de abrir una PR: `git fetch` y actualizar tu rama con `develop` (`git rebase origin/develop`, o merge si hay dudas).
- Ramas de vida corta: **una tarjeta no debería durar más de 1 día de trabajo**. Si crece, se divide la tarjeta.
- Push de tu rama al menos al terminar cada sesión de trabajo.
- **Merge a `develop`:** squash merge (un commit por tarjeta). **`develop` → `main`:** merge commit, solo en los checkpoints (fin de H2, 19-12 y el cierre del 22-12).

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
```

- Un commit = un cambio lógico. Nada de «cambios varios» ni «wip» en lo que llega a la PR.
- Siempre se cita el ID de la tarjeta. Si el cambio toca `api` y `web` a la vez, se prefiere un commit por capa.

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
- [ ] Compila: `./mvnw verify` (`api`) y/o `ng build` (`web`) en verde.
- [ ] Cumple todos los criterios de aceptación de la tarjeta.
- [ ] La API devuelve DTOs (nunca entidades) y valida entradas con Bean Validation.
- [ ] Errores gestionados con Problem Details; sin `catch` que oculte excepciones.
- [ ] Asociaciones en `LAZY` y sin N+1 en las consultas nuevas.
- [ ] Los formularios Angular usan Reactive Forms.
- [ ] Rutas y endpoints protegidos por rol cuando corresponde.
- [ ] Sin secretos, credenciales, `console.log`/`System.out` ni código comentado.
- [ ] `ENTIDADES.md` y README actualizados si procede.
- [ ] La PR es pequeña y se limita a una tarjeta.

**Reglas de revisión**

- Mínimo **2 aprobaciones** de miembros distintos del autor para fusionar.
- Objetivo: responder a una PR en **4 horas laborables**.
- El revisor comprueba criterios de aceptación, el checklist, legibilidad y nombres, y **prueba el cambio** en local si toca lógica o pantalla.
- Comentarios concretos y respetuosos. Distinguid «bloqueante» de «sugerencia».
- El autor resuelve los comentarios, no el revisor. Quien aprueba no vuelve a fusionar sin que estén resueltos todos los bloqueantes.
- Fusiona el autor, con squash, cuando haya 2 aprobaciones y la rama esté al día.
- **Definición de «terminado»:** fusionada en `develop`, criterios cumplidos y tarjeta movida a `Terminado`.

## 7. Normas de código

**Backend (`/api`)**

- Paquetes por funcionalidad: `auth`, `usuario`, `etiqueta`, `test`, `pregunta`, `realizacion`, `estadistica`, `common` (errores, seguridad, utilidades). Dentro: `controller`, `service`, `repository`, `domain`, `dto`.
- Nombres de dominio en español (igual que `ENTIDADES.md`) y sufijos técnicos en inglés (`TestController`, `PreguntaService`).
- Controladores finos, lógica en servicios, DTO en la frontera.
- Entradas validadas con anotaciones Bean Validation; errores siempre como `ProblemDetail` mediante el manejador común.
- Listados con `Pageable`; consultas con `@EntityGraph` o consultas propias; comprobar el log SQL para evitar N+1.
- Perfiles: `dev` (H2 en memoria y datos de prueba) y `prod` (PostgreSQL persistente y base limpia). Los secretos solo en variables de entorno.

**Frontend (`/web`)**

- Estructura: `core/` (interceptores, guards, servicios globales), `shared/`, `pages/<funcionalidad>`, `components/`, `services/`.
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

- `README.md`: cómo arrancar `api` y `web` en `dev` y `prod`, variables de entorno, usuarios de prueba, enlace a Figma y librería de gráficos (tarjeta T-33).
- `ENTIDADES.md`: se actualiza en la misma PR que cambia el modelo.
- Comentarios solo donde el _porqué_ no sea evidente; no se documenta lo que ya dice el código.
- Decisiones de equipo (librerías, convenciones nuevas) se anotan en el README o en esta guía mediante una PR.

## 9. Uso de IA generativa

- Está permitido y recomendado en todas las fases (análisis, diseño, implementación).
- Cada miembro sube a `ia/<su-nombre>/` la exportación de su **última conversación completa** con el asistente, en `.md` o `.pdf`, con el nombre `<tarea>_<fecha>` (por ejemplo `T-12_2026-12-17.md`). Conviene subirlas a medida que avanzáis (tarjetas T-34 a T-37).
- No se pega en la IA ni se exporta información sensible (contraseñas, secretos, datos personales).
- El código generado se lee, se prueba y se entiende antes de subirlo.

## 10. Calendario y entrega

| Fecha                       | Objetivo                                                          |
| --------------------------- | ----------------------------------------------------------------- |
| lun 14 – mar 15 dic         | H0 Fundación                                                      |
| 15 – 17 dic                 | H1 Núcleo API                                                     |
| 17 – 19 dic                 | H2 Flujo completo; PR `develop` → `main` de checkpoint el 19      |
| 19 – 21 dic                 | H3 Cierre funcional (el fin de semana es colchón, sin obligación) |
| **mar 22 dic, 18:00**       | _Feature freeze_: solo correcciones                               |
| **mié 23 dic, hasta 10:00** | Verificación final y tag `v1.0`                                   |
| **mié 23 dic, 11:00**       | Límite de entrega                                                 |

**Checklist de entrega (T-38)**

- [ ] Todas las tarjetas `Alta` en `Terminado`.
- [ ] PR `develop` → `main` con 2 aprobaciones, fusionada.
- [ ] `main` arranca desde cero en `dev` (H2) y en `prod` (PostgreSQL con base limpia y admin inicial).
- [ ] `ng build --configuration production` compila.
- [ ] Login con ambos roles y flujo completo: crear pregunta → crear test → realizarlo → ver resultado y estadísticas.
- [ ] README completo y carpeta `ia/` con una exportación por miembro.
- [ ] Tag `v1.0` creado sobre el commit de `main` y **subido al remoto** (`git push origin v1.0`) antes de las 11:00.
