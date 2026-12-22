# README de arranque y entornos (T-33)

Conversación con Gemini (18/12/2026, 08:25 – 08:36). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. Sin credenciales ni secretos reales.

---

## Usuario

Necesito redactar el prompt para la tarjeta **[T-33] README de arranque y entornos** (issue #38). Siguiendo la misma estructura que en las tarjetas anteriores, si tienes alguna duda de cómo llevar adelante esta tarjeta pregúntame antes de realizarlo.

---

## Gemini

Prompt definitivo para la Tarjeta **[T-33] README de arranque y entornos (issue #38)**:

> **Rol y Contexto:**
> Actúa como un desarrollador Senior Full-Stack (Spring Boot + Angular) y mentor técnico. Te adjunto `Proyecto-Oposiciones.zip` con el estado actual del repositorio (`/api`, `/web` y normas del equipo).
>
> **Mi Tarea:**
> Crear/actualizar el `README.md` raíz con: requisitos previos, arranque de `api` y `web` en `dev` y `prod`, variables de entorno necesarias (sin secretos reales), usuarios de prueba (`ADMIN` / `USER`), enlace a Figma, librería de gráficos utilizada y estructura del repositorio.
> **Criterio de aceptación:** un compañero sin contexto debe ser capaz de levantar el proyecto completo siguiendo únicamente el `README.md`.
>
> **Instrucciones de Ejecución Obligatorias:**
> 1. Revisar `api/pom.xml`, `application*.properties`, `DataInitializer`, `web/package.json`, `web/angular.json` y `web/src/environments/environment*.ts` sin inventar ningún dato.
> 2. Dejar marcadores `<!-- TODO: ... -->` si falta algún dato no presente en el código.
> 3. Redactar en español, con comandos listos para copiar y pegar, tablas limpias y sección de solución de problemas frecuentes.

Antes de darlo por cerrado, me faltan dos datos que no están en el código fuente:
1. ¿Cuál es el enlace de Figma del proyecto?
2. ¿Qué librería de gráficos habéis elegido finalmente para `/web`?

---

## Usuario

El enlace de Figma es `https://www.figma.com/design/DL77Ua2Towsnms8tKqFq73/Proyecto-Oposiciones?node-id=0-1&p=f&t=gaM8VCh00oxBmqEs-0`. En cuanto a la librería de gráficos, adjunto captura de `web/package.json` con las dependencias actuales.

---

## Gemini

Revisando la captura de `web/package.json`, todavía no hay ninguna librería de gráficos instalada en `dependencies` (solo están Angular `^22.2.0`, Bootstrap `^5.3.8`, ng-bootstrap `^21.0.0`, Popper.js `^2.11.8`, RxJS `~7.8.0`, TypeScript `~6.0.2` y Vitest `^5.0.0`).

Con el enlace de Figma y estas dependencias reales, el `README.md` raíz queda listo para copiar y pegar:
- **Diseño en Figma** enlazado en la cabecera y nota indicando que la librería de gráficos está pendiente de instalar.
- **Requisitos previos:** Java 21, Maven Wrapper (`./mvnw` / `mvnw.cmd`), Node.js LTS, npm `11.19.0`, Angular CLI `^22.2.2` y Git.
- **Estructura del repositorio:** árbol detallado de `/api` (`common/error`, `config`, `etiqueta`, `health`, `pregunta`, `realizacion`, `security`, `test`, `usuario`) y `/web` (`core`, `shared`, `components`, `pages`, `environments`).
- **Arranque en `dev` y `prod`:** comandos tanto para Linux/macOS como para Windows, explicando el `fileReplacements` de `angular.json`.
- **Variables de entorno (sin secretos):** `SPRING_PROFILES_ACTIVE`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET` y `CORS_ALLOWED_ORIGINS`.
- **Usuarios de prueba en `dev`**, ejecución de tests (`./mvnw test` y `npm test`) y solución de problemas frecuentes (`8080`/`4200` ocupados, CORS, `401`/`403`).

**Pendiente de revisar antes de hacer commit:**
1. Actualizar la línea de librería de gráficos cuando se instale en `web/package.json`.
2. Verificar los nombres exactos de propiedades en `application-prod.*` y las credenciales reales de los usuarios de prueba en `DataInitializer` / `data.sql`.