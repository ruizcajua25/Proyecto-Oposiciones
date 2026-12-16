package com.example.proyecto_oposiciones_api.errores;

import com.example.proyecto_oposiciones_api.common.error.BusinessRuleException;
import com.example.proyecto_oposiciones_api.common.error.ConflictException;
import com.example.proyecto_oposiciones_api.common.error.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador solo para tests: lanza cada tipo de error para comprobar que todos salen como
 * Problem Details.
 */
@RestController
@RequestMapping("/api/test-errores")
public class ErroresTestController {

    public record Entrada(@NotBlank String nombre, @Min(1) Integer edad) {
    }

    @GetMapping("/not-found")
    public void notFound() {
        throw new NotFoundException("Test", 99L);
    }

    @GetMapping("/conflict")
    public void conflict() {
        throw new ConflictException("Ya existe una etiqueta con ese nombre");
    }

    @GetMapping("/business-rule")
    public void businessRule() {
        throw new BusinessRuleException("No se puede borrar un test con realizaciones");
    }

    @GetMapping("/forbidden")
    public void forbidden() {
        throw new AccessDeniedException("detalle interno que no debe salir");
    }

    @GetMapping("/error-interno")
    public void errorInterno() {
        throw new IllegalStateException("fallo en SELECT * FROM usuario");
    }

    @PostMapping("/validacion")
    public void validacion(@Valid @RequestBody Entrada entrada) {
    }
}