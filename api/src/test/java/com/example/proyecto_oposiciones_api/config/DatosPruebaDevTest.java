package com.example.proyecto_oposiciones_api.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.proyecto_oposiciones_api.etiqueta.repository.EtiquetaRepository;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Comprueba el contenido de ejemplo del perfil dev (T-59). Usa su propia base H2 en memoria para no
 * mezclar los datos con los demás tests de integración, que parten de una base vacía.
 */
@SpringBootTest(
    properties = {
      "app.datos-prueba.contenido=true",
      "spring.datasource.url=jdbc:h2:mem:datosprueba;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
    })
@ActiveProfiles("dev")
class DatosPruebaDevTest {

  @Autowired TestRepository tests;
  @Autowired PreguntaRepository preguntas;
  @Autowired EtiquetaRepository etiquetas;
  @Autowired RealizacionTestRepository realizaciones;
  @Autowired CommandLineRunner cargarDatosPrueba;

  @org.junit.jupiter.api.Test
  @Transactional(readOnly = true)
  void haySuficienteVolumenParaProbarPaginacionYFiltros() {
    var todos = tests.findAll();
    assertThat(todos).hasSizeGreaterThan(25);
    assertThat(todos.stream().filter(Test::isActivo).count()).isGreaterThan(15);
    assertThat(todos.stream().filter(t -> !t.isActivo()).count()).isGreaterThanOrEqualTo(5);
    assertThat(preguntas.count()).isGreaterThan(40);
    assertThat(etiquetas.count()).isGreaterThanOrEqualTo(10);
    // Todo test publicado tiene preguntas
    assertThat(todos.stream().filter(Test::isActivo))
        .allSatisfy(t -> assertThat(t.getPreguntas()).isNotEmpty());
  }

  @org.junit.jupiter.api.Test
  void user_y_maria_tienen_historial_de_mas_de_una_pagina() {
    for (String usuario : new String[] {"user", "maria"}) {
      var pagina =
          realizaciones.findByUsuarioUsernameIgnoreCaseAndEstado(
              usuario, EstadoRealizacion.FINALIZADA, PageRequest.of(0, 10));
      assertThat(pagina.getTotalElements()).as(usuario).isGreaterThan(10);
    }
  }

  @org.junit.jupiter.api.Test
  void cargarDeNuevoNoDuplicaNada() throws Exception {
    long tests0 = tests.count();
    long preguntas0 = preguntas.count();
    long realizaciones0 = realizaciones.count();

    cargarDatosPrueba.run();

    assertThat(tests.count()).isEqualTo(tests0);
    assertThat(preguntas.count()).isEqualTo(preguntas0);
    assertThat(realizaciones.count()).isEqualTo(realizaciones0);
  }
}
