# Fallos encontrados issues y asignación

Conversación con Claude Code (18/12/2026). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. El contenido y la intención de cada petición son los originales. Las respuestas de Claude se reproducen tal cual.

## Usuario

He encontrado los siguientes fallos. Crea las issues correspondientes en el proyecto y asígnalas de forma equitativa a cada miembro del grupo.

> **Vista Usuario**
> - El historial de realizaciones no se actualiza cuando el usuario finaliza un nuevo test.
> - El inicio de la vista de usuario no actualiza los tests realizados al completar uno nuevo.
> - Al elegir un test desde el inicio, debería abrirse directamente el test y no el catálogo.
> - Al entregar un test, deben mostrarse las preguntas acertadas y falladas.
> - El botón «Ver tests» debería tener el mismo aspecto en toda la aplicación (#F08A30).
> - Desde la lista de todos los tests de práctica debería poder accederse a cada uno de ellos.
>
> **Vista Admin**
> - Una pregunta recién creada no aparece en el banco de preguntas al añadir preguntas a un test.
> - Extra: indicar en cuántos tests aparece cada pregunta.
>
> **General**
> - Incorporar más datos de prueba para poder probar la paginación y los filtros.
>
> **Opcional**
> - Mejorar la vista principal de la página.

## Usuario

He encontrado los siguientes fallos. Crea las issues correspondientes en el proyecto y asígnalas de forma equitativa a cada miembro del grupo. Comprueba que siguen reproduciéndose antes de crearlas.

> **Vista Usuario**
> - El historial de realizaciones no se actualiza cuando el usuario finaliza un nuevo test.
> - El inicio de la vista de usuario no actualiza los tests realizados al completar uno nuevo.
> - Al elegir un test desde el inicio, debería abrirse directamente el test y no el catálogo.
> - Al entregar un test, deben mostrarse las preguntas acertadas y falladas.
> - El botón «Ver tests» debería tener el mismo aspecto en toda la aplicación (#F08A30).
> - Desde la lista de todos los tests de práctica debería poder accederse a cada uno de ellos.
>
> **Vista Admin**
> - Una pregunta recién creada no aparece en el banco de preguntas al añadir preguntas a un test.
> - Extra: indicar en cuántos tests aparece cada pregunta.
>
> **General**
> - Incorporar más datos de prueba para poder probar la paginación y los filtros.
>
> **Opcional**
> - Mejorar la vista principal de la página.

## Claude

Issues follow a format ("[T-NN] título", labels api/web/…, body with Hito/Prioridad). Now I'll read the relevant code.

## Claude

Estoy comprobando por qué no arranca la API (probablemente el puerto 8080 ya está ocupado).

## Claude

No puedo levantar la API en este entorno (falla la conexión de loopback del sandbox), así que compruebo los fallos leyendo el código. Sigo con el resto de piezas.

## Claude

Todo confirmado salvo dos puntos que explico al final. Creo las issues (T-50 a T-59), repartidas 3/3/2/2 y agrupadas por archivos para evitar conflictos.

## Claude

He creado las 10 issues en el repositorio, #97 a #106, numeradas T-50 a T-59 como las anteriores. Cada una lleva etiquetas, criterios de aceptación y un responsable. No pude arrancar la API (falla la conexión local del entorno), así que comprobé los fallos leyendo el código y no ejecutando la app.

**Confirmados en el código (8 de 10)**
- **Aciertos y fallos al entregar:** la pantalla posterior es provisional y solo muestra la puntuación.
- **«Ver tests» en el inicio:** apunta a `/catalogo` en vez de al test.
- **Color del botón:** solo el primero es naranja, y `--aula-naranja` es `#ff9b45`; `#F08A30` solo se usa al pasar el ratón.
- **Tests de práctica:** el USER no tiene ningún botón en las filas del listado.
- **Banco de preguntas:** `listarPreguntasDisponibles()` devuelve datos mock, por eso no aparecen las preguntas nuevas.
- **Datos de prueba:** hay 6 tests y 15 preguntas, con páginas de 10 apenas se ve la paginación.
- **Preguntas por test:** el dato no existe hoy en la API.
- **«Tests realizados» del inicio:** cuenta también las realizaciones en curso.

**No reproducidos por código (2)**
- **Historial sin actualizar (#98) y «Tests realizados» sin actualizar (#99):** ambas pantallas piden los datos de nuevo en cada visita. No encontré por qué no se actualizan, así que las dejé abiertas pidiendo localizar la causa real. Conviene que quien las coja las reproduzca primero.

**Reparto**

| Responsable | Issues |
|---|---|
| Fran (`borrerogufra25-collab`) | #97 aciertos y fallos al entregar, #98 historial, #99 «Tests realizados» |
| Chema (`chema161`) | #100 «Ver tests» al test, #101 color `#F08A30`, #102 mejorar la vista principal (opcional) |
| Marta (`melguizogamar25-png`) | #103 tests de práctica accesibles, #104 en cuántos tests aparece cada pregunta |
| Juan (`ruizcajua25`) | #105 banco de preguntas mock, #106 más datos de prueba |

Agrupé por archivos para evitar conflictos de merge. Por ejemplo, las tres de Chema tocan `home-page.html` y las de Fran giran alrededor del resultado de una realización.

