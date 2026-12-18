# API: permitir varias respuestas correctas en una pregunta (T-45)

Conversación con Claude (18/12/2026, 10:22 – 11:55). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas, errores menores de 1–2 líneas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. Se conserva el hallazgo de la revisión posterior: la tarjeta T-46 de Fran ya había aplicado el mismo cambio en `develop`.

---

## Usuario

Soy Chema y debo completar la tarjeta **[T-45] API: permitir varias respuestas correctas en una pregunta** (issue #84) en la rama `45-api-permitir-varias-respuestas-correctas-en-una-pregunta`. Adjunto `Proyecto-Oposiciones.zip` y las capturas de las tarjetas T-45 y T-46 y de la tabla de cobertura de requisitos del PDF.

**Problema actual:** `PreguntaService.validarReglasRespuestas` exige exactamente 1 respuesta correcta (`correctas != 1`), pero la regla de negocio RN-05 dice «al menos 1» y los datos de prueba incluyen preguntas de respuesta múltiple. Como resultado, crear o editar una pregunta con varias correctas devuelve un `422` y fallan `crearConVariasCorrectasDevuelve201` y `actualizarModificaAnadeYElimina` de `PreguntaIntegracionTest` (tarjeta T-46 de Fran).

**Criterios de aceptación:**
1. Se acepta ≥ 1 respuesta correcta; con 0 correctas sigue devolviendo `422`.
2. El mensaje de error es acorde a RN-05 (por ejemplo: «La pregunta debe tener al menos una respuesta correcta»).

**Instrucciones:**
1. Revisar `PreguntaService.java`, `Pregunta.java` (`validarRespuestas`), `GlobalExceptionHandler.java` y los tests `PreguntaControllerTest` / `PreguntaIntegracionTest` para confirmar que no hay otro punto que exija `== 1` ni mensajes contradictorios, y comprobar duplicidades en `PreguntaRequest`.
2. Alcance mínimo: sin tocar `PreguntaIntegracionTest` de la T-46 ni archivos ajenos.
3. Explicar qué línea cambia, por qué concuerda con `Pregunta.validarRespuestas()` y cómo se asegura el `422` con `ProblemDetail` cuando hay 0 correctas.
4. Entregar el código exacto del método y los comandos para verificar con `./mvnw test`.

---

## Claude

El cambio está aplicado en un solo archivo. No se pudo ejecutar `mvnw test` (no había Maven ni dependencias ni red); solo se comprobó la sintaxis.

### Diagnóstico

- **Un único punto con la regla `== 1`:** la línea `if (correctas != 1)` de `PreguntaService.validarReglasRespuestas`. Es la única en toda la API.
- **`Pregunta.validarRespuestas()` ya cumple RN-05:** exige 2 respuestas y que alguna sea correcta («al menos 1 respuesta correcta»). Es una `IllegalStateException`, la red de seguridad de la entidad.
- **`PreguntaRequest` no duplica la regla:** solo tiene `@Size(min = 2, max = 6)` sobre la lista.
- **`GlobalExceptionHandler` no cambia:** `handleBusinessRule` ya convierte cualquier `BusinessRuleException` en un `ProblemDetail` con 422.
- **Tests:** `PreguntaIntegracionTest` ya contiene `crearConVariasCorrectasDevuelve201`, `crearSinCorrectasDevuelve422` y `actualizarModificaAnadeYElimina`, y ninguno comprueba el texto del mensaje, así que cambiarlo no los rompe.

### El cambio (`pregunta/service/PreguntaService.java`)

Antes:
```java
private void validarReglasRespuestas(PreguntaRequest request) {
    long correctas = request.respuestas().stream()
            .filter(r -> Boolean.TRUE.equals(r.correcta()))
            .count();

    if (correctas != 1) {
        throw new BusinessRuleException("La pregunta debe tener exactamente una respuesta correcta");
    }
}
```

Después:
```java
private void validarReglasRespuestas(PreguntaRequest request) {
    boolean hayCorrecta = request.respuestas().stream()
            .anyMatch(r -> Boolean.TRUE.equals(r.correcta()));

    if (!hayCorrecta) {
        throw new BusinessRuleException("La pregunta debe tener al menos una respuesta correcta");
    }
}
```

**Por qué así:**
- Ya no hace falta contar: lo que pide RN-05 es saber si existe alguna correcta, y `anyMatch` lo expresa directamente.
- Se mantiene `Boolean.TRUE.equals(...)` porque `correcta` es `Boolean`, no `boolean`, y así un `null` cuenta como no correcta sin lanzar `NullPointerException`.
- El método ahora dice lo mismo que `Pregunta.validarRespuestas()`.
- **Cómo se garantiza el 422 con 0 correctas:** `crear` y `actualizar` llaman a `validarReglasRespuestas` lo primero, antes de tocar la entidad. Con 0 correctas se lanza `BusinessRuleException` y `GlobalExceptionHandler` devuelve un `ProblemDetail` con status 422 y ese texto en `detail`. La `IllegalStateException` de la entidad nunca llega a ejecutarse: si lo hiciera, el cliente recibiría un 500 en vez de un 422.

### Verificación (PowerShell, desde `api`)

```powershell
.\mvnw test -Dtest=PreguntaIntegracionTest
.\mvnw test
```

Deben pasar las preguntas con una correcta, con varias y el `422` con 0 correctas. A mano, con la API arrancada: `POST /api/preguntas` como ADMIN con una correcta → 201, varias → 201 y ninguna → 422 con `"detail": "La pregunta debe tener al menos una respuesta correcta"`.

### Fuera de alcance, pero afecta

El formulario web de preguntas también exigía **exactamente una** correcta (`pregunta-form-page.ts`: `if (correctas !== 1)`, y dos textos en `pregunta-form-page.html`). Aunque la API ya lo acepte, la interfaz seguiría bloqueando las preguntas de respuesta múltiple; habría que abrir una tarjeta `web` pequeña para cambiar `!== 1` por `< 1` y ajustar los textos.

---

## Usuario

Vuelve a revisar el proyecto (adjunto el ZIP actualizado) para ver si alguno de los cambios afecta a las acciones que has realizado antes.

---

## Claude

**La T-45 ya está resuelta en `develop`:**
- La **T-46 de Fran** (PR #90, commit `63746d9`) metió el mismo cambio en `PreguntaService.validarReglasRespuestas`, con el mismo mensaje. Además corrigió el 500 que daba la edición de preguntas (modificaba una lista no modificable), añadió los tests de 0, 1 y varias correctas y ajustó el formulario web.
- Una simulación de merge confirma que, si se abre la PR de la T-45, **da conflicto** en `PreguntaService.java`.
- La rama remota de la T-45 tiene una variable `hayCcorrecta` con doble «c»; es inofensiva, pero está mal escrita.

**Recomendación:** no abrir la PR, cerrar el issue #84 como duplicado de la T-46 y borrar la rama, tras confirmar con Fran que cubre los dos criterios de la T-45.
