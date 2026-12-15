package com.example.proyecto_oposiciones_api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Datos de prueba, solo en dev (ENTIDADES.md §7: admin y user, etiquetas, preguntas, tests y
 * realizaciones).
 * TODO: rellenar cuando existan las entidades y repositorios (tarjeta T-30).
 */
@Configuration
@Profile("dev")
public class DatosPruebaDev {

  @Bean
  CommandLineRunner cargarDatosPrueba() {
    return args -> {
      // se irá completando con las entidades
    };
  }
}
