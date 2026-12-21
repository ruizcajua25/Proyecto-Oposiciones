package com.example.proyecto_oposiciones_api.common.error;

import com.example.proyecto_oposiciones_api.usuario.service.PasswordIncorrectaException;
import com.example.proyecto_oposiciones_api.usuario.service.UsuarioDuplicadoException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.core.PropertyReferenceException;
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

/**
 * Único punto donde se convierten las excepciones en respuestas HTTP. Todo error sale como
 * {@link ProblemDetail} (RFC 9457). Los errores propios de Spring MVC (405, 415, JSON mal
 * formado...) ya los resuelve la clase padre en ese mismo formato.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler{

    /** Un campo inválido: lo que recibe el front dentro de {@code invalid-params}. */
    public record CampoInvalido(String campo, String mensaje) {
    }

    // ---------- Excepciones de dominio ----------

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return problema(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler(UsuarioDuplicadoException.class)
    public ProblemDetail handleUsuarioDuplicado(UsuarioDuplicadoException ex) {
        return problema(HttpStatus.CONFLICT, "Usuario duplicado", ex.getMessage());
    }

    @ExceptionHandler(PasswordIncorrectaException.class)
    public ProblemDetail handlePasswordIncorrecta(PasswordIncorrectaException ex) {
        return problema(HttpStatus.BAD_REQUEST, "Contraseña incorrecta", ex.getMessage());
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

    /**
     * Ordenación por una propiedad que no existe (p. ej. {@code ?sort=zzz}). Spring Data la lanza
     * directa o envuelta en {@link InvalidDataAccessApiUsageException}; es un error del cliente.
     */
    @ExceptionHandler({PropertyReferenceException.class, InvalidDataAccessApiUsageException.class})
    public ProblemDetail handleOrdenacionInvalida(RuntimeException ex) {
        if (!esPropiedadInexistente(ex)) {
            return handleUnexpected(ex);
        }
        return problema(HttpStatus.BAD_REQUEST, "Parámetro no válido",
                "La ordenación solicitada (sort) no es válida.");
    }

    private static boolean esPropiedadInexistente(Throwable ex) {
        for (Throwable causa = ex; causa != null; causa = causa.getCause()) {
            if (causa instanceof PropertyReferenceException) {
                return true;
            }
        }
        return false;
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

