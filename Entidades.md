# Entidades.md — Modelo de datos v1.0

Fuente de verdad del modelo. **Cualquier cambio en una entidad se hace en la misma PR que modifica el código y actualiza este fichero.**

## 1. Convenciones generales

- Clave primaria: `id` de tipo `LONG` autogenerado (`IDENTITY`).
- Fechas: `Instant` (UTC) en Java, `TIMESTAMP` en base de datos.
- **Todas las asociaciones en `LAZY`.** Las consultas que necesiten datos relacionados usan grafos de entidad (`@EntityGraph`) o consultas específicas.
- Las entidades **nunca** salen por la API: siempre DTO.
- Nombres de tabla en `snake_case` en plural; clases Java con el nombre de la entidad.
- Esquema: lo genera Hibernate (`create-drop` en `dev`, `update` en `prod`); no hay herramienta de migraciones en la v1.0.

## 2. Enumerados

| Enum                | Valores                  |
| ------------------- | ------------------------ |
| `Rol`               | `USER`, `ADMIN`          |
| `EstadoRealizacion` | `EN_CURSO`, `FINALIZADA` |
| `ModoRealizacion`   | `PRACTICA`, `SIMULACRO`  |

## 3. Entidades

### 3.1 Usuario (`usuarios`)

| Atributo         | Tipo         | Nulable | Restricciones / validaciones                                                                                        |
| ---------------- | ------------ | ------- | ------------------------------------------------------------------------------------------------------------------- |
| `id`             | BIGINT       | No      | PK                                                                                                                  |
| `username`       | VARCHAR(50)  | No      | Único; 3–50 caracteres; solo letras, números, `.`, `_`, `-`                                                         |
| `email`          | VARCHAR(120) | No      | Único; formato email (`@Email`)                                                                                     |
| `password`       | VARCHAR(255) | No      | Hash BCrypt; la contraseña en claro exige entre 8 y 72 caracteres con letra y número; nunca aparece en un DTO de salida |
| `rol`            | ENUM `Rol`   | No      | `USER` o `ADMIN`                                                                                                    |
| `activo`         | BOOLEAN      | No      | Por defecto `true`                                                                                                  |
| `fecha_creacion` | TIMESTAMP    | No      | Se rellena al crear                                                                                                 |

### 3.2 Etiqueta (`etiquetas`)

| Atributo | Tipo        | Nulable | Restricciones / validaciones                                                             |
| -------- | ----------- | ------- | ---------------------------------------------------------------------------------------- |
| `id`     | BIGINT      | No      | PK                                                                                       |
| `nombre` | VARCHAR(30) | No      | Único sin distinguir mayúsculas; 2–30 caracteres (ej.: fácil, medio, difícil, simulacro) |

### 3.3 Test (`tests`)

| Atributo             | Tipo          | Nulable | Restricciones / validaciones             |
| -------------------- | ------------- | ------- | ---------------------------------------- |
| `id`                 | BIGINT        | No      | PK                                       |
| `nombre`             | VARCHAR(150)  | No      | 3–150 caracteres                         |
| `descripcion`        | VARCHAR(1000) | Sí      | Máx. 1000 caracteres                     |
| `activo`             | BOOLEAN       | No      | Por defecto `true`; el borrado es lógico |
| `creado_por`         | BIGINT        | No      | FK → `usuarios.id` (debe ser `ADMIN`)    |
| `fecha_creacion`     | TIMESTAMP     | No      | Automática                               |
| `fecha_modificacion` | TIMESTAMP     | Sí      | Se actualiza en cada edición             |

_Derivados (no se almacenan):_ puntuación máxima del test = suma de `TestPregunta.puntuacion`.

### 3.4 Pregunta (`preguntas`)

| Atributo         | Tipo          | Nulable | Restricciones / validaciones   |
| ---------------- | ------------- | ------- | ------------------------------ |
| `id`             | BIGINT        | No      | PK                             |
| `enunciado`      | VARCHAR(1000) | No      | No vacío; máx. 1000 caracteres |
| `creado_por`     | BIGINT        | No      | FK → `usuarios.id`             |
| `fecha_creacion` | TIMESTAMP     | No      | Automática                     |

### 3.5 Respuesta (`respuestas`)

| Atributo      | Tipo         | Nulable | Restricciones / validaciones                    |
| ------------- | ------------ | ------- | ----------------------------------------------- |
| `id`          | BIGINT       | No      | PK                                              |
| `pregunta_id` | BIGINT       | No      | FK → `preguntas.id`                             |
| `texto`       | VARCHAR(500) | No      | No vacío; máx. 500 caracteres                   |
| `correcta`    | BOOLEAN      | No      | Una pregunta puede tener una o varias correctas |
| `orden`       | INT          | No      | ≥ 1; orden de presentación                      |

### 3.6 TestPregunta (`test_preguntas`) — asociación Test–Pregunta con datos propios

| Atributo      | Tipo         | Nulable | Restricciones / validaciones                                             |
| ------------- | ------------ | ------- | ------------------------------------------------------------------------ |
| `id`          | BIGINT       | No      | PK                                                                       |
| `test_id`     | BIGINT       | No      | FK → `tests.id`                                                          |
| `pregunta_id` | BIGINT       | No      | FK → `preguntas.id`                                                      |
| `puntuacion`  | DECIMAL(5,2) | No      | > 0; por defecto 1,00 (puntuación de la pregunta **dentro de ese test**) |
| `orden`       | INT          | No      | ≥ 1                                                                      |
|               |              |         | Única `(test_id, pregunta_id)`                                           |

### 3.7 RealizacionTest (`realizaciones_test`)

| Atributo              | Tipo                     | Nulable | Restricciones / validaciones                        |
| --------------------- | ------------------------ | ------- | --------------------------------------------------- |
| `id`                  | BIGINT                   | No      | PK                                                  |
| `usuario_id`          | BIGINT                   | No      | FK → `usuarios.id`                                  |
| `test_id`             | BIGINT                   | No      | FK → `tests.id`                                     |
| `estado`              | ENUM `EstadoRealizacion` | No      | `EN_CURSO` al iniciar                               |
| `fecha_inicio`        | TIMESTAMP                | No      | Automática                                          |
| `fecha_fin`           | TIMESTAMP                | Sí      | Nulo mientras está `EN_CURSO`                       |
| `puntuacion_obtenida` | DECIMAL(7,2)             | Sí      | Solo al finalizar; ≥ 0                              |
| `puntuacion_maxima`   | DECIMAL(7,2)             | Sí      | Copia de la puntuación máxima del test al finalizar |
| `modo`                | ENUM `ModoRealizacion`   | No      | Por defecto `PRACTICA`; se fija al iniciar          |
| `tiempo_limite_segundos`   | INT                 | Sí      | Solo en `SIMULACRO`: 90 s por pregunta del test     |
| `tiempo_utilizado_segundos` | INT                | Sí      | Se calcula al finalizar                             |

_Derivado:_ porcentaje = `puntuacion_obtenida / puntuacion_maxima × 100`.

### 3.8 RespuestaRealizacion (`respuestas_realizacion`)

Resultado de una pregunta concreta dentro de una realización.

| Atributo              | Tipo         | Nulable | Restricciones / validaciones          |
| --------------------- | ------------ | ------- | ------------------------------------- |
| `id`                  | BIGINT       | No      | PK                                    |
| `realizacion_id`      | BIGINT       | No      | FK → `realizaciones_test.id`          |
| `pregunta_id`         | BIGINT       | No      | FK → `preguntas.id`                   |
| `correcta`            | BOOLEAN      | No      | Resultado de la corrección            |
| `puntuacion_obtenida` | DECIMAL(5,2) | No      | ≥ 0                                   |
|                       |              |         | Única `(realizacion_id, pregunta_id)` |

Las respuestas marcadas por el usuario se guardan en la tabla intermedia `respuesta_seleccionada` (`respuesta_realizacion_id`, `respuesta_id`; PK compuesta).

## 4. Relaciones y reglas de borrado

| Relación                               | Tipo | Clave foránea                                                  | Borrado / cascada                                                                  |
| -------------------------------------- | ---- | -------------------------------------------------------------- | ---------------------------------------------------------------------------------- |
| Usuario → Test (crea)                  | 1:N  | `tests.creado_por`                                             | `RESTRICT`; los usuarios se desactivan (`activo=false`), no se borran              |
| Usuario → Pregunta (crea)              | 1:N  | `preguntas.creado_por`                                         | `RESTRICT`                                                                         |
| Usuario → RealizacionTest              | 1:N  | `realizaciones_test.usuario_id`                                | `RESTRICT`                                                                         |
| Pregunta → Respuesta                   | 1:N  | `respuestas.pregunta_id`                                       | `CASCADE` + `orphanRemoval` (con las limitaciones de RN-06)                        |
| Test → TestPregunta                    | 1:N  | `test_preguntas.test_id`                                       | `CASCADE`                                                                          |
| Pregunta → TestPregunta                | 1:N  | `test_preguntas.pregunta_id`                                   | `RESTRICT` (no se borra una pregunta usada en un test)                             |
| Test ↔ Pregunta                        | N:M  | vía `test_preguntas` (con `puntuacion` y `orden`)              | —                                                                                  |
| Test ↔ Etiqueta                        | N:M  | tabla `test_etiqueta` (`test_id`, `etiqueta_id`, PK compuesta) | Al borrar un test o una etiqueta se eliminan solo las filas de la tabla intermedia |
| Test → RealizacionTest                 | 1:N  | `realizaciones_test.test_id`                                   | `RESTRICT`; el test se borra de forma lógica                                       |
| RealizacionTest → RespuestaRealizacion | 1:N  | `respuestas_realizacion.realizacion_id`                        | `CASCADE`                                                                          |
| Pregunta → RespuestaRealizacion        | 1:N  | `respuestas_realizacion.pregunta_id`                           | `RESTRICT`                                                                         |
| RespuestaRealizacion ↔ Respuesta       | N:M  | tabla `respuesta_seleccionada`                                 | `CASCADE` desde `respuestas_realizacion`; `RESTRICT` desde `respuestas`            |

## 5. Diagrama relacional

```mermaid
erDiagram
    USUARIO ||--o{ TEST : crea
    USUARIO ||--o{ PREGUNTA : crea
    USUARIO ||--o{ REALIZACION_TEST : realiza
    TEST ||--o{ TEST_PREGUNTA : contiene
    PREGUNTA ||--o{ TEST_PREGUNTA : "se usa en"
    PREGUNTA ||--|{ RESPUESTA : tiene
    TEST }o--o{ ETIQUETA : "etiquetado con"
    TEST ||--o{ REALIZACION_TEST : "es realizado en"
    REALIZACION_TEST ||--o{ RESPUESTA_REALIZACION : registra
    PREGUNTA ||--o{ RESPUESTA_REALIZACION : "es respondida en"
    RESPUESTA_REALIZACION }o--o{ RESPUESTA : selecciona

    USUARIO {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password
        enum rol
        boolean activo
        timestamp fecha_creacion
    }
    ETIQUETA {
        bigint id PK
        varchar nombre UK
    }
    TEST {
        bigint id PK
        varchar nombre
        varchar descripcion
        boolean activo
        bigint creado_por FK
        timestamp fecha_creacion
        timestamp fecha_modificacion
    }
    PREGUNTA {
        bigint id PK
        varchar enunciado
        bigint creado_por FK
        timestamp fecha_creacion
    }
    RESPUESTA {
        bigint id PK
        bigint pregunta_id FK
        varchar texto
        boolean correcta
        int orden
    }
    TEST_PREGUNTA {
        bigint id PK
        bigint test_id FK
        bigint pregunta_id FK
        decimal puntuacion
        int orden
    }
    REALIZACION_TEST {
        bigint id PK
        bigint usuario_id FK
        bigint test_id FK
        enum estado
        timestamp fecha_inicio
        timestamp fecha_fin
        decimal puntuacion_obtenida
        decimal puntuacion_maxima
        enum modo
        int tiempo_limite_segundos
        int tiempo_utilizado_segundos
    }
    RESPUESTA_REALIZACION {
        bigint id PK
        bigint realizacion_id FK
        bigint pregunta_id FK
        boolean correcta
        decimal puntuacion_obtenida
    }
```

Tablas intermedias (no son entidades JPA propias): `test_etiqueta` y `respuesta_seleccionada`.

### Notas de mapeo (T-15: `Etiqueta`, `Test`, `TestPregunta`)

- **N:M `Test`–`Etiqueta`:** la entidad dueña es `Test` (`@JoinTable` `test_etiqueta`, columnas `test_id` y `etiqueta_id`; la PK compuesta resulta de usar `Set`). `Etiqueta.tests` es el lado inverso (`mappedBy`, `LAZY`). Las colecciones se exponen en solo lectura y se modifican con `Test.agregarEtiqueta/quitarEtiqueta`, que sincronizan ambos lados.
- **Borrar una etiqueta:** al ser `Test` el lado dueño, hay que llamar antes a `EtiquetaRepository.desvincularDeTests(id)`, que borra solo las filas de `test_etiqueta`.
- **`etiquetas.nombre`:** la restricción `UNIQUE` de la BD distingue mayúsculas; la unicidad sin distinguirlas la comprueba el servicio (`existsByNombreIgnoreCase`, y `...AndIdNot` al editar).
- **Fechas:** `Instant` mapeado explícitamente a `TIMESTAMP` (sin zona). `fecha_creacion` se rellena en `@PrePersist` y `fecha_modificacion` en `@PreUpdate`; si solo cambian las colecciones, el servicio llama a `Test.marcarComoModificado()`.
- **`tests.creado_por` / `test_preguntas.test_id` / `test_preguntas.pregunta_id`:** no actualizables tras la creación. Que el creador sea `ADMIN` (y RN-07, RN-08) lo valida el servicio, no el mapeo.
- **`TestPregunta`:** solo se crea desde `Test.agregarPregunta(...)`; `Test.preguntas` lleva `cascade=ALL` + `orphanRemoval` y `@OrderBy("orden")`.


## 6. Reglas de negocio

**Usuarios y roles**

- **RN-01.** El registro público siempre crea usuarios con rol `USER`. El rol nunca se recibe del cliente.
- **RN-02.** `ADMIN` gestiona (crea, edita, borra) etiquetas, tests y preguntas. `USER` consulta tests activos, los realiza y ve solo sus propios resultados y estadísticas.
- **RN-03.** El primer `ADMIN` en `dev` viene de los datos de prueba; en `prod` se crea desde variables de entorno.
- **RN-04.** Para cambiar la contraseña hay que indicar la actual. Los usuarios no se borran: se desactivan.

**Preguntas, tests y etiquetas**

- **RN-05.** Una pregunta tiene entre 2 y 6 respuestas y al menos 1 correcta; puede tener varias correctas.
- **RN-06.** Si una pregunta ya tiene respuestas registradas en alguna realización, sus respuestas pueden editarse (texto, `correcta`) pero no eliminarse. No se puede borrar una pregunta asociada a un test.
- **RN-07.** Una pregunta puede estar en varios tests con puntuación distinta en cada uno, y no se repite dentro de un mismo test.
- **RN-08.** Un test tiene `puntuacion` total > 0 para poder realizarse (al menos una pregunta). Un test con realizaciones solo permite editar nombre, descripción y etiquetas: su composición queda bloqueada. También puede publicarse o pasarse a borrador. El borrado de un test es lógico (`activo=false`) y desaparece del catálogo de los `USER`.

**Realización y puntuación**

- **RN-09.** Una pregunta puntúa su `TestPregunta.puntuacion` solo si el conjunto de respuestas marcadas coincide **exactamente** con el conjunto de respuestas correctas (todo o nada); en otro caso puntúa 0. No hay penalización por fallo ni por dejar en blanco.
- **RN-10.** Estados: `EN_CURSO` → `FINALIZADA`. Un usuario no puede tener más de una realización `EN_CURSO` del mismo test: al iniciar de nuevo se reutiliza la existente, con su modo original.
- **RN-11.** Al iniciar una realización, la API nunca devuelve qué respuestas son correctas. Se conocen tras finalizar o, en modo `PRACTICA`, al comprobar una pregunta concreta (RN-16).
- **RN-12.** Al finalizar se crean todas las `RespuestaRealizacion` (una por pregunta del test, incluidas las sin responder), se guardan las puntuaciones y `puntuacion_maxima`. Una realización `FINALIZADA` es inmutable.
- **RN-13.** Las puntuaciones guardadas no se recalculan si después se edita una pregunta.
- **RN-14.** Un usuario solo puede ver y finalizar sus propias realizaciones.
- **RN-15.** Las estadísticas solo cuentan realizaciones `FINALIZADA`.
- **RN-16.** La comprobación al momento solo está disponible en modo `PRACTICA` y con la realización `EN_CURSO`.
- **RN-17.** En `SIMULACRO` el tiempo límite es de 90 segundos por pregunta y la web entrega la realización al agotarse. La API guarda el límite, pero no lo hace cumplir al finalizar.

**Repaso**

- **RN-18.** Se pueden repasar las preguntas no acertadas (falladas o en blanco) de una realización finalizada, o las de todas las realizaciones finalizadas sobre tests publicados. El repaso se corrige sin guardarse: no crea entidades ni altera historial o estadísticas.

## 7. Datos de prueba (solo `dev`)

Usuarios `admin`, `user` y `maria`, 10 etiquetas, unas 50 preguntas de respuesta única y múltiple, 31 tests (25 publicados y 6 borradores) y realizaciones de ejemplo. Credenciales en el [README](README.md).
