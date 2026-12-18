# Fallos encontrados: issues y asignación

Conversación con Claude Code (18/12/2026). Exportación de los mensajes del usuario y las respuestas del asistente; se omiten las salidas de herramientas.

## Usuario

he encontrado todos estos fallos: crea las issues en el proyecto y asígnalo de forma equitativa a cada uno del grupo. Comprueba que sigue fallando antes de crearlas

<pasted_content id="c918">
Vista Usuario:

* El Historial de realizaciones de un usuario no se actualiza cuando finaliza un nuevo test
* En el inicio de la vista de usuario no actualiza los test realizados cuando se completa uno nuevo
* En el inicio de la vista de usuario, cuando vas a elegir un test debería mandarte al testo y no a ver tests(catalogo de tests)
* Cuando se entrega un test después de finalizarlo, debe mostrar las preguntas acertadas y falladas
* El botón de ver tests debería ser igual para todos (#F08A30)
* Cuando estás en todos los tests de práctica se debería acceder a ellos desde esa lista de todos los tests

Vista Admin:
* Cuando se crea una nueva pregunta, no aparece cuando añades preguntas en un tests en el apartado de banco de preguntas
* Extra: indicar en cuantos tests aparece esa pregunta

General:
* Meter más datos de pruebas para probar paginación y filtros

Opcional:
*Mejorar la vista principal de la página
</pasted_content id="c918">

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

