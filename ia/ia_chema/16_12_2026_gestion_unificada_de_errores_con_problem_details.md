# API: gestión unificada de errores con Problem Details (T-14)

Conversación con Claude (16/12/2026, 10:51 – 13:28). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas, errores menores de 1–2 líneas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. Se conserva el error real del `@Override` de `GlobalExceptionHandler`, cuya causa se descubrió tras varios intentos.

---

## Usuario

Soy Chema y debo implementar la tarjeta **[T-14] Gestión unificada de errores con Problem Details** (issue #19) en `/api`. Adjunto `Proyecto-Oposiciones.zip` (repositorio actual), `ad-psp-2026.zip` (proyectos de clase de Acceso a Datos y PSP, referencia estricta de estilo y sintaxis) y la captura de la tarjeta.

**Requisitos y criterios de aceptación:**
- Crear un `@RestControllerAdvice` (`GlobalExceptionHandler`) que devuelva siempre `ProblemDetail` (RFC 7807 / RFC 9457).
- Crear las excepciones de dominio `NotFound` (404), `Conflict` (409) y `BusinessRule` (400 o 422 según la convención del equipo).
- Validación (`400`, con lista estructurada de campos y mensajes), `401`, `403`, `404`, `409` y `500` devuelven siempre `ProblemDetail`.
- Ningún error, especialmente el `500`, expone trazas, nombres de clases internas ni mensajes SQL.
- Dejar documentadas las excepciones de dominio y cómo debe lanzarlas el resto del equipo.

**Instrucciones:**
1. Revisar `Intrucciones_equipo.md`, `AGENTS.md` y `api/pom.xml` (paquetes, dependencias y estilo) y los `GlobalExceptionHandler` de `01_PrimerEjemplo` y `07_Filtrado` (y el manejo de seguridad de `10_SeguridadJWT`).
2. Solo clases nativas de Spring Boot 3+ (`ProblemDetail`, `ResponseEntityExceptionHandler`, `MethodArgumentNotValidException`…), sin librerías de terceros.
3. Entregar estructura de carpetas, código completo (excepciones, handler y, para los 401/403, `AuthenticationEntryPoint` y `AccessDeniedHandler`), explicación de cada decisión y un bloque Markdown de documentación para el equipo.

---

## Claude

No he podido compilar: aquí no hay Maven, ni dependencias de Spring, ni red, y el JDK es el 21 cuando el proyecto pide el 25. Solo he comprobado la sintaxis; los tests los ejecutas tú.

### Qué he revisado

- **Dependencias:** el `pom.xml` ya trae `spring-boot-starter-validation`, `spring-boot-starter-security`, Lombok y `spring-boot-starter-security-test`.
- **Paquete:** `Intrucciones_equipo.md` §7 manda `common` para errores. La seguridad ya vive en `security/`, así que los manejadores de 401/403 van allí junto a `SecurityConfig`.
- **Estado del 401:** `SecurityConfig` devolvía un 401 con el cuerpo vacío (`HttpStatusEntryPoint`) y el 403 no tenía manejador propio.
- **Clase:** `01_PrimerEjemplo` y `07_Filtrado` extienden `ResponseEntityExceptionHandler`, sobrescriben `handleMethodArgumentNotValid` y devuelven la lista en `invalid-params`. En `10_SeguridadJWT`, `JwtAuthenticationEntryPoint` y `JwtAccessDeniedHandler` están **vacíos**, así que no hay modelo de clase para escribir el 401/403.
- **422 frente a 400:** ningún documento del equipo fija la convención; se elige **422** para `BusinessRule`, dejando el 400 a la validación de formato (a confirmar con Juan en la PR).

### Estructura

```
api/src/main/java/com/example/proyecto_oposiciones_api/
├── common/error/
│   ├── NotFoundException.java
│   ├── ConflictException.java
│   ├── BusinessRuleException.java
│   └── GlobalExceptionHandler.java
└── security/
    ├── ProblemDetailAuthenticationEntryPoint.java   (nuevo)
    ├── ProblemDetailAccessDeniedHandler.java        (nuevo)
    └── SecurityConfig.java                          (modificado)

api/src/test/java/com/example/proyecto_oposiciones_api/common/error/
├── ErroresTestController.java
└── GlobalExceptionHandlerTest.java
```

### Excepciones de dominio

Son `RuntimeException` sencillas; su `message` es lo que verá el cliente.

```java
package com.example.proyecto_oposiciones_api.common.error;

/** El recurso pedido no existe. Se traduce en un 404. */
public class NotFoundException extends RuntimeException {

  public NotFoundException(String message) {
    super(message);
  }

  public NotFoundException(String recurso, Object id) {
    super(recurso + " con id " + id + " no encontrado");
  }
}
```

```java
package com.example.proyecto_oposiciones_api.common.error;

/** La operación choca con el estado actual de los datos. Se traduce en un 409. */
public class ConflictException extends RuntimeException {

  public ConflictException(String message) {
    super(message);
  }
}
```

```java
package com.example.proyecto_oposiciones_api.common.error;

/** La petición es válida pero incumple una regla de negocio. Se traduce en un 422. */
public class BusinessRuleException extends RuntimeException {

  public BusinessRuleException(String message) {
    super(message);
  }
}
```

### `GlobalExceptionHandler`

```java
package com.example.proyecto_oposiciones_api.common.error;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  /** Un campo inválido: lo que recibe el front dentro de {@code invalid-params}. */
  public record CampoInvalido(String campo, String mensaje) {
  }

  // ---------- Excepciones de dominio ----------

  @ExceptionHandler(NotFoundException.class)
  public ProblemDetail handleNotFound(NotFoundException ex) {
    return problema(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
  }

  @ExceptionHandler(ConflictException.class)
  public ProblemDetail handleConflict(ConflictException ex) {
    return problema(HttpStatus.CONFLICT, "Conflicto", ex.getMessage());
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ProblemDetail handleBusinessRule(BusinessRuleException ex) {
    // 422: la petición está bien formada pero no se puede procesar por una regla de negocio
    ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422),
        ex.getMessage());
    problema.setTitle("Regla de negocio incumplida");
    return problema;
  }

  // ---------- Validación (400) ----------

  @Override
  protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status,
      WebRequest request) {
    List<CampoInvalido> campos = ex.getBindingResult().getAllErrors().stream()
        .map(GlobalExceptionHandler::aCampoInvalido)
        .toList();
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemaValidacion(campos));
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
    List<CampoInvalido> campos = ex.getConstraintViolations().stream()
        .map(GlobalExceptionHandler::aCampoInvalido)
        .toList();
    return problemaValidacion(campos);
  }

  // ---------- Seguridad (401 / 403) ----------

  @ExceptionHandler(AuthenticationException.class)
  public ProblemDetail handleAuthentication(AuthenticationException ex) {
    return problema(HttpStatus.UNAUTHORIZED, "No autenticado",
        "Autenticación requerida o credenciales no válidas.");
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
    return problema(HttpStatus.FORBIDDEN, "Acceso denegado",
        "No tienes permisos para realizar esta acción.");
  }

  // ---------- Base de datos y errores inesperados ----------

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
    log.warn("Violación de integridad de datos", ex);
    return problema(HttpStatus.CONFLICT, "Conflicto",
        "La operación entra en conflicto con los datos existentes.");
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail handleUnexpected(Exception ex) {
    // La causa real solo va al log del servidor, nunca al cliente
    log.error("Error interno no controlado", ex);
    return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno",
        "Se ha producido un error interno. Inténtalo de nuevo más tarde.");
  }

  // ---------- Utilidades ----------

  private static ProblemDetail problema(HttpStatus status, String titulo, String detalle) {
    ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalle);
    problema.setTitle(titulo);
    return problema;
  }

  private static ProblemDetail problemaValidacion(List<CampoInvalido> campos) {
    ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Error de validación",
        "La petición contiene datos no válidos.");
    problema.setProperty("invalid-params", campos);
    return problema;
  }

  // No se devuelve el valor rechazado: podría ser una contraseña u otro dato sensible
  private static CampoInvalido aCampoInvalido(ObjectError error) {
    String campo = error instanceof FieldError fieldError
        ? fieldError.getField()
        : error.getObjectName();
    return new CampoInvalido(campo, error.getDefaultMessage());
  }

  private static CampoInvalido aCampoInvalido(ConstraintViolation<?> violacion) {
    String campo = null;
    for (Path.Node nodo : violacion.getPropertyPath()) {
      campo = nodo.getName();
    }
    return new CampoInvalido(campo, violacion.getMessage());
  }
}
```

**Decisiones:**
1. **`extends ResponseEntityExceptionHandler`**, como en clase: ya convierte en `ProblemDetail` los errores típicos de Spring MVC (405, 415, JSON mal formado, parámetro ausente, ruta inexistente).
2. **Lista de validación:** `MethodArgumentNotValidException` se convierte en `CampoInvalido(campo, mensaje)` y la lista va en la propiedad extra `invalid-params` (el mismo nombre que en clase). Diferencias deliberadas con el código de clase: no se devuelve `rejectedValue` (podría ser una contraseña) y en `ConstraintViolationException` el `detail` es un texto fijo, porque `ex.getMessage()` incluye rutas internas como `metodo.arg0`.
3. **500 sin filtraciones:** el cliente recibe siempre un texto fijo; la causa real va solo a `log.error`.
4. **`DataIntegrityViolationException` → 409:** su mensaje incluye SQL, que prohíbe el criterio; se responde un 409 genérico y el detalle se guarda en el log.
5. **Por qué el advice también maneja `AuthenticationException` y `AccessDeniedException`:** sin esos dos métodos, el `@ExceptionHandler(Exception.class)` los capturaría cuando se lanzan desde un controlador o un `@PreAuthorize` y un 403 acabaría como 500.

### 401/403 desde la cadena de filtros

Los fallos de URL (sin token o sin rol) ocurren antes de llegar a un controlador, así que el advice no los ve. Los dos componentes siguientes **delegan** en el `HandlerExceptionResolver` de Spring MVC, que ejecuta el `GlobalExceptionHandler`: el formato sale de un único sitio y no hace falta tocar Jackson.

```java
package com.example.proyecto_oposiciones_api.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Component
public class ProblemDetailAuthenticationEntryPoint implements AuthenticationEntryPoint {

  private final HandlerExceptionResolver resolver;

  public ProblemDetailAuthenticationEntryPoint(
      @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
    this.resolver = resolver;
  }

  @Override
  public void commence(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException authException) {
    resolver.resolveException(request, response, null, authException);
  }
}
```

```java
package com.example.proyecto_oposiciones_api.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Component
public class ProblemDetailAccessDeniedHandler implements AccessDeniedHandler {

  private final HandlerExceptionResolver resolver;

  public ProblemDetailAccessDeniedHandler(
      @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
    this.resolver = resolver;
  }

  @Override
  public void handle(HttpServletRequest request, HttpServletResponse response,
      AccessDeniedException accessDeniedException) {
    resolver.resolveException(request, response, null, accessDeniedException);
  }
}
```

**Cambio mínimo en `SecurityConfig.java`** (fichero compartido): se borran los imports de `HttpStatus` y `HttpStatusEntryPoint`, `apiChain` pasa a recibir los dos manejadores y el bloque `exceptionHandling` queda así:
```java
SecurityFilterChain apiChain(HttpSecurity http,
    ProblemDetailAuthenticationEntryPoint entryPoint,
    ProblemDetailAccessDeniedHandler accessDeniedHandler) throws Exception {
  // ...
  .exceptionHandling(e -> e
      .authenticationEntryPoint(entryPoint)
      .accessDeniedHandler(accessDeniedHandler))
```

### Tests

Se añade un controlador **solo de test** (`ErroresTestController`, en `src/test`) que lanza cada tipo de error, y 7 tests con MockMvc (mismo estilo que `HealthControllerTest`: `@SpringBootTest`, `@AutoConfigureMockMvc`, `@ActiveProfiles("dev")`). Cubren 404, 409, 422, 400 con `invalid-params`, 403 sin el texto interno, 401 sin token contra la cadena de seguridad real y 500 comprobando que la respuesta no contiene `SELECT`, `IllegalStateException` ni `com.example`. Se ejecutan con `.\mvnw verify` desde `api`; si algo no compila, los puntos a mirar primero son el `@Qualifier("handlerExceptionResolver")`, `HttpStatusCode.valueOf(422)` y los imports de `org.springframework.boot.webmvc.test.autoconfigure`.

### Documentación para el equipo (`Errores.md`, raíz del repo)

````markdown
# Errores de la API (Problem Details)

Todas las respuestas de error de la API son **`ProblemDetail`** (RFC 9457,
`Content-Type: application/problem+json`). Los gestiona `GlobalExceptionHandler`
(`common/error`). **No hay que construir respuestas de error a mano.**

## Regla de oro

En controladores y servicios, para un error **se lanza una excepción** y ya está.
Nunca `try/catch` que lo oculte, nunca `ResponseEntity` de error a mano.

## Excepciones de dominio (`common/error`)

| Excepción               | HTTP | Cuándo lanzarla                                        |
| ----------------------- | ---- | ------------------------------------------------------ |
| `NotFoundException`     | 404  | El recurso pedido no existe                            |
| `ConflictException`     | 409  | Choca con el estado actual (duplicado, recurso en uso) |
| `BusinessRuleException` | 422  | Petición válida que incumple una regla de negocio      |

```java
// 404
Test test = testRepository.findById(id)
    .orElseThrow(() -> new NotFoundException("Test", id));

// 409
if (etiquetaRepository.existsByNombre(nombre)) {
  throw new ConflictException("Ya existe una etiqueta con ese nombre");
}

// 422
if (realizacionRepository.existsByTestId(id)) {
  throw new BusinessRuleException("No se puede borrar un test con realizaciones");
}
```

El **mensaje de la excepción lo ve el usuario**: en castellano, claro, sin SQL, sin
nombres de clases y sin datos de otros usuarios.

## Errores que salen solos (no se lanzan a mano)

| HTTP | Origen                                                                 |
| ---- | ---------------------------------------------------------------------- |
| 400  | `@Valid` en un `@RequestBody` o `@Validated` fallido (ver abajo)       |
| 401  | Sin token, token inválido o credenciales incorrectas (login)           |
| 403  | Usuario autenticado sin el rol necesario                               |
| 409  | La BD rechaza el dato (p. ej. único duplicado): `DataIntegrityViolation` |
| 500  | Cualquier excepción no controlada. Mensaje genérico; la causa va al log |

## Forma de la respuesta

```json
{
  "title": "Error de validación",
  "status": 400,
  "detail": "La petición contiene datos no válidos.",
  "instance": "/api/etiquetas",
  "invalid-params": [
    { "campo": "nombre", "mensaje": "no debe estar vacío" }
  ]
}
```

- `detail` es el texto para mostrar al usuario.
- `invalid-params` solo aparece en los 400 de validación.

## Prohibido

- Devolver el mensaje de una excepción genérica (`ex.getMessage()`) al cliente.
- `catch (Exception e)` que oculte el error o devuelva `null`.
- Lanzar `RuntimeException` o `IllegalStateException` con texto para el usuario:
  usa la excepción de dominio que corresponda.
````

---

## Usuario

Explícame mejor, paso a paso, lo que hay que hacer: ni me has explicado dónde crear las carpetas ni qué decisiones has tomado para cada `.java`.

---

## Claude

Rehago la guía con la ruta exacta de cada carpeta y archivo y la razón de cada decisión, en PowerShell desde la raíz del repo:

- **Paso 0:** comprobar la rama con `git branch --show-current`.
- **Paso 1: carpetas.** El código vive en `api\src\main\java\com\example\proyecto_oposiciones_api\`. Solo hay que crear `common\error` (los errores son código compartido, según §7) y su equivalente en `src\test`; `security` ya existe y es donde van los dos manejadores. Los archivos se pueden crear con `New-Item ... -ItemType File` o con IntelliJ (clic derecho → *New* → *Java Class*, que escribe el `package`).
- **Paso 2: excepciones.** Extienden `RuntimeException` para no declarar `throws` y porque `@Transactional` hace rollback por defecto con excepciones *runtime*. Una clase por tipo de error; el handler decide el HTTP según la clase. `NotFoundException` tiene dos constructores: el segundo evita que cada compañero invente su frase (`new NotFoundException("Test", 5L)` → «Test con id 5 no encontrado»). `BusinessRule` usa 422 por la razón anterior.
- **Paso 3: handler, por bloques.** Cabecera (`@RestControllerAdvice`, `@Slf4j`, herencia), record `CampoInvalido`, excepciones de dominio, validación (400), seguridad (401/403, con la trampa del `Exception.class`), base de datos y 500, y utilidades. El orden de los métodos da igual: Spring elige siempre el manejador más específico.
- **Paso 4: manejadores de seguridad.** Por qué existen (sin token, Spring Security rechaza en un filtro antes de llegar a ningún controlador), por qué delegan en `HandlerExceptionResolver` (en `10_SeguridadJWT` están vacíos y escribir el JSON a mano duplicaría el formato) y para qué sirven `@Component`, `@Qualifier` y el `null` del medio (no hay controlador asociado).
- **Paso 5: `SecurityConfig`.** Los tres cambios exactos, antes y después (imports, firma de `apiChain`, bloque `exceptionHandling`).
- **Paso 6: compilar y probar a mano.** `.\mvnw compile`, `.\mvnw spring-boot:run` y, en otra terminal, `curl.exe -i http://localhost:8080/api/loquesea`: debe devolver `401`, `application/problem+json` y el cuerpo con `"title":"No autenticado"` (antes salía vacío). Se usa `curl.exe` porque en PowerShell `curl` es otro comando.
- **Paso 7: tests.** Creación de los dos archivos y qué cubre cada uno; `.\mvnw verify` debe pasar los 7 tests nuevos más los existentes (`HealthControllerTest` sigue esperando un 401).
- **Paso 8: documentación.** Crear `Errores.md` en la raíz con el bloque Markdown anterior.
- **Paso 9: subir los cambios.** `git add api/src Errores.md`, **nunca** `git add .` (la copia de Windows tiene modificados archivos de `.idea/`), commit, push y PR `[T-14] Gestión unificada de errores con Problem Details` con `Closes #19`, avisando en el chat de que se ha tocado `SecurityConfig`.

---

## Usuario

Me aparece un error en el `@Override` de `handleMethodArgumentNotValid` (adjunto captura). ¿Sabrías decirme qué ocurre y cómo solucionarlo?

---

## Claude

El subrayado rojo significa que Java no encuentra en `ResponseEntityExceptionHandler` ningún método con esa firma exacta. La firma usada es la de los proyectos de clase, que compilaban con Spring Boot 4.1.x, mientras que el proyecto usa 4.2.0. La hipótesis era que esa versión habría cambiado la firma, aunque no se podía comprobar (sin las librerías de Spring).

Para averiguarlo y arreglarlo: leer el mensaje al pasar el ratón por encima; o borrar el método y regenerarlo con `Alt + Insert` → *Override Methods...* (`Ctrl + O`), que usa la firma real de la versión; revisar los cuatro imports (`HttpHeaders`, `HttpStatusCode`, `MethodArgumentNotValidException`, `WebRequest`) y que `@Nullable` sea `org.jspecify.annotations.Nullable`. Advertencia: no sustituirlo por un `@ExceptionHandler(MethodArgumentNotValidException.class)`, porque la clase padre ya tiene uno y Spring fallaría al arrancar por mapeo ambiguo.

---

## Usuario

Esto es lo que aparece (captura del menú de arreglos rápidos con «Remove annotation», «Extract method…»).

---

## Claude

Ese menú es el de `Alt + Enter`, y que ofrezca «Remove annotation» confirma que IntelliJ no encuentra ningún método con esa firma en la superclase. No hay que elegir ninguna de esas opciones, porque solo esconden el `@Override`. Se pide regenerar el método con *Override Methods...* y pegar la firma generada. Si el método no aparece en la lista, se revisa que `ResponseEntityExceptionHandler` no esté en rojo (recargar Maven) y se abre su código con `Ctrl + clic` para ver la firma real.

---

## Usuario

Ahora faltaría arreglar el error de `GlobalExceptionHandler` (captura con el código completo de la clase).

---

## Claude

La causa real aparece en la primera línea de la captura, y **no era la versión de Spring** como se había supuesto antes:

```java
public class GlobalExceptionHandler extends RuntimeException{
```

La clase **extiende `RuntimeException`** y debe extender `ResponseEntityExceptionHandler`. El método `handleMethodArgumentNotValid` solo existe en esa clase, así que Java no tenía nada que sustituir y daba «Method does not override method from its superclass». Probablemente se coló al crear la clase en IntelliJ, cuando el autocompletado sugirió `RuntimeException` como superclase.

Arreglo:
```java
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
```

Con la importación `org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler` (`Alt + Mayús + Intro` → *Import class*) y `lombok.extern.slf4j.Slf4j` si sale en rojo. Sin `@RestControllerAdvice` Spring no reconoce la clase como manejador de errores. Después de corregirlo, el `@Override` y el aviso «no usages» deben desaparecer, el contador de errores de IntelliJ debe pasar a 0 (los avisos amarillos restantes son sobre todo el corrector ortográfico en español) y se ejecuta `.\mvnw verify` desde `api`.
