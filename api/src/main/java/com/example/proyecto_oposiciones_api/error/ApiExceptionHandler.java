package com.example.proyecto_oposiciones_api.error;

import com.example.proyecto_oposiciones_api.usuario.service.UsuarioDuplicadoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Errores como Problem Details (RFC 9457). Hereda de {@link ResponseEntityExceptionHandler} para
 * que las validaciones (400) y demás errores de Spring MVC también salgan en ese formato.
 * T-14 ampliará este manejador.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(UsuarioDuplicadoException.class)
  ProblemDetail duplicado(UsuarioDuplicadoException e) {
    ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    pd.setTitle("Usuario duplicado");
    return pd;
  }
}
