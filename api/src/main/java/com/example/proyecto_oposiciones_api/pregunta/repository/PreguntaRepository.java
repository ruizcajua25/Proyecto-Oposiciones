package com.example.proyecto_oposiciones_api.pregunta.repository;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {
}
