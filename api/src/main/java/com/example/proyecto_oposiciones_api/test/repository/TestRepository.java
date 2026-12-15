package com.example.proyecto_oposiciones_api.test.repository;

import com.example.proyecto_oposiciones_api.test.domain.Test;
import org.springframework.data.jpa.repository.JpaRepository;

/** Las consultas con paginación y @EntityGraph se añaden en T-17. */
public interface TestRepository extends JpaRepository<Test, Long> {
}
