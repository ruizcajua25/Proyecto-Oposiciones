package com.example.proyecto_oposiciones_api.test.controller;

import com.example.proyecto_oposiciones_api.test.dto.PreguntaComposicionRequest;
import com.example.proyecto_oposiciones_api.test.dto.TestComposicionResponse;
import com.example.proyecto_oposiciones_api.test.service.TestComposicionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

/** Composición de un test. Solo ADMIN (RN-02). */
@RestController
@RequestMapping("/api/tests/{testId}/preguntas")
@PreAuthorize("hasRole('ADMIN')")
public class TestComposicionController {

  private final TestComposicionService composicionService;

  public TestComposicionController(TestComposicionService composicionService) {
    this.composicionService = composicionService;
  }

  @GetMapping
  public TestComposicionResponse obtener(@PathVariable Long testId) {
    return composicionService.obtener(testId);
  }

  @PutMapping
  public TestComposicionResponse actualizar(
      @PathVariable Long testId,
      @RequestBody @NotNull List<@NotNull @Valid PreguntaComposicionRequest> preguntas) {
    return composicionService.actualizar(testId, preguntas);
  }

  /**
   * Validar los elementos de una lista lanza esta excepción y no la que trata el manejador común.
   * Aquí se devuelve con el mismo formato (propiedad {@code errors}).
   */
  @ExceptionHandler(HandlerMethodValidationException.class)
  ProblemDetail handleValidacion(HandlerMethodValidationException ex) {
    Map<String, String> errores = new LinkedHashMap<>();
    for (ParameterValidationResult resultado : ex.getParameterValidationResults()) {
      Integer indice = resultado.getContainerIndex();
      String campo = indice == null ? "preguntas" : "preguntas[" + indice + "]";
      if (resultado instanceof ParameterErrors bean) {
        bean.getFieldErrors()
            .forEach(
                e -> errores.putIfAbsent(campo + "." + e.getField(), e.getDefaultMessage()));
      } else {
        resultado
            .getResolvableErrors()
            .forEach(e -> errores.putIfAbsent(campo, e.getDefaultMessage()));
      }
    }
    ProblemDetail problema =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "La petición no es válida");
    problema.setTitle("Error de validación");
    problema.setProperty("errors", errores);
    return problema;
  }
}
