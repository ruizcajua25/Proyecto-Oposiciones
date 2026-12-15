package com.example.proyecto_oposiciones_api.health;

import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

  private final Environment environment;

  public HealthController(Environment environment) {
    this.environment = environment;
  }

  @GetMapping("/health")
  public Map<String, Object> health() {
    return Map.of("status", "UP", "perfiles", environment.getActiveProfiles());
  }
}
