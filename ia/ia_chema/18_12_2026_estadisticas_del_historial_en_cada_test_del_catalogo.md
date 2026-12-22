# Web: estadísticas del historial en cada test del catálogo (T-61)

Conversación con Gemini (18/12/2026, 18:11 – 18:51). Se incluyen los mensajes del usuario y las respuestas del asistente; se omiten salidas de herramientas y comandos de `git commit`.

> **Nota:** los prompts del usuario se han reformulado para mejorar su redacción y adoptar un tono profesional. Se conservan los errores reales encontrados durante la implementación en `EstadisticaController.java` y `EstadisticaRepository.java`.

---

## Usuario

Pasamos a la tarjeta **[T-61] Web: estadísticas del historial en cada test del catálogo** (issue #124). Adjunto la issue para generar el prompt definitivo y empezar a implementarla.

---

## Gemini

Prompt definitivo para la Tarjeta **[T-61] Web: estadísticas del historial en cada test del catálogo (issue #124)**:

> **Rol y Contexto:**
> Actúa como un desarrollador Full Stack Senior (Spring Boot + Angular 22 *standalone* con Bootstrap 5). Te proporciono los archivos relevantes de `/api` y `/web` junto con las normas del equipo.
>
> **Mi Tarea:**
> Completar la Tarjeta `[T-61]` (issue #124): en el catálogo de tests, cada tarjeta/fila debe mostrar estadísticas reales basadas en el historial de realizaciones del usuario autenticado (nunca mocks). Si no lo ha realizado nunca, mostrar `"Aún no lo has realizado"`.
> - **Datos a mostrar:** número de intentos, nota media, mejor nota, última nota (con fecha), evolución/tendencia respecto al intento anterior, tiempo medio empleado y porcentaje de aciertos.
> - **Criterio clave:** exponer estos datos sin hacer una petición por test (evitar N+1 en frontend y en backend).

Para empezar a implementarla, pásame:
1. Del frontend (`/web`): `catalogo-tests-page.ts`, `catalogo-tests-page.html`, `test.model.ts` y `test.service.ts`.
2. Del backend (`/api`): `TestController`, `TestService`, `RealizacionTest`, `EstadoRealizacion` y `EstadisticaService`.

---

## Usuario

Ya te he subido todos los archivos solicitados junto con `RespuestaRealizacion.java`, `RealizacionTestRepository.java`, `RespuestaRealizacionRepository.java`, `EstadisticaRepository.java` y `TestResumenResponse.java`.

---

## Gemini

### Enfoque de diseño (una sola consulta agregada, sin N+1)

En lugar de tocar `TestResumenResponse` (que también usa el `ADMIN`), añadimos un único endpoint agregado **`GET /api/estadisticas/por-test`** solo para el usuario autenticado, calculado en una sola consulta JPQL sobre las realizaciones `FINALIZADA`:
- `intentos`: número de veces finalizado.
- `notaMedia`: media de `(puntuacionObtenida / puntuacionMaxima) * 10` (redondeada a 2 decimales).
- `mejorNota`: nota máxima sobre 10.
- `ultimaNota` y `ultimaFecha`: del último intento.
- `tendencia`: `ultimaNota - penultimaNota` (`null` si solo hay 1 intento).
- `tiempoMedioSegundos`: media de `Duration.between(fechaInicio, fechaFin).getSeconds()`.
- `porcentajeAciertos`: misma fórmula de `EstadisticaService.porcentaje(aciertos, preguntas)`.

Si un test del catálogo no aparece en esa respuesta, en el frontend se muestra «Aún no lo has realizado».

### Parte 1: Backend (`/api`)

#### 1. `EstadisticasPorTestResponse.java`
```java
package com.example.proyecto_oposiciones_api.estadistica.dto;

import java.time.Instant;

public record EstadisticasPorTestResponse(
    Long testId,
    long intentos,
    Double notaMedia,
    Double mejorNota,
    Double ultimaNota,
    Instant ultimaFecha,
    Double tendencia,
    Long tiempoMedioSegundos,
    Double porcentajeAciertos) {}
```

#### 2. Consulta en `EstadisticaRepository.java`
```java
  /** Realizaciones finalizadas del usuario con sus totales de aciertos y tiempos. */
  @Query(
      """
      select new com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository$IntentoPorTest(
          r.test.id, r.id, r.fechaInicio, r.fechaFin, r.puntuacionObtenida, r.puntuacionMaxima,
          count(rr.id), count(case when rr.correcta = true then 1 end))
      from RealizacionTest r left join r.respuestas rr
      where r.estado = :estado and lower(r.usuario.username) = lower(:username)
      group by r.test.id, r.id, r.fechaInicio, r.fechaFin, r.puntuacionObtenida, r.puntuacionMaxima
      order by r.fechaFin desc
      """)
  List<IntentoPorTest> intentosPorTest(
      @Param("username") String username, @Param("estado") EstadoRealizacion estado);

  record IntentoPorTest(
      Long testId,
      Long realizacionId,
      Instant fechaInicio,
      Instant fechaFin,
      java.math.BigDecimal puntuacionObtenida,
      java.math.BigDecimal puntuacionMaxima,
      long preguntas,
      long aciertos) {}
```

#### 3. Método `porTestDetallado` en `EstadisticaService.java`
```java
  @Transactional(readOnly = true)
  public List<EstadisticasPorTestResponse> porTestDetallado(String username) {
    List<EstadisticaRepository.IntentoPorTest> filas =
        repositorio.intentosPorTest(username, EstadoRealizacion.FINALIZADA);

    Map<Long, List<EstadisticaRepository.IntentoPorTest>> porTest =
        filas.stream().collect(Collectors.groupingBy(EstadisticaRepository.IntentoPorTest::testId));

    List<EstadisticasPorTestResponse> resultado = new ArrayList<>();
    for (Map.Entry<Long, List<EstadisticaRepository.IntentoPorTest>> entry : porTest.entrySet()) {
      List<EstadisticaRepository.IntentoPorTest> intentos = entry.getValue();
      long totalIntentos = intentos.size();

      List<Double> notas =
          intentos.stream()
              .map(i -> notaSobre10(i.puntuacionObtenida(), i.puntuacionMaxima()))
              .filter(Objects::nonNull)
              .toList();

      Double notaMedia =
          notas.isEmpty()
              ? null
              : redondear2(notas.stream().mapToDouble(Double::doubleValue).average().orElse(0));
      Double mejorNota =
          notas.isEmpty()
              ? null
              : redondear2(notas.stream().mapToDouble(Double::doubleValue).max().orElse(0));

      Double ultimaNota =
          notaSobre10(intentos.get(0).puntuacionObtenida(), intentos.get(0).puntuacionMaxima());
      Double penultimaNota =
          intentos.size() > 1
              ? notaSobre10(intentos.get(1).puntuacionObtenida(), intentos.get(1).puntuacionMaxima())
              : null;
      Double tendencia =
          (ultimaNota != null && penultimaNota != null)
              ? redondear2(ultimaNota - penultimaNota)
              : null;

      long totalPreguntas = intentos.stream().mapToLong(EstadisticaRepository.IntentoPorTest::preguntas).sum();
      long totalAciertos = intentos.stream().mapToLong(EstadisticaRepository.IntentoPorTest::aciertos).sum();

      List<Long> duraciones =
          intentos.stream()
              .filter(i -> i.fechaInicio() != null && i.fechaFin() != null)
              .map(i -> Math.max(0, java.time.Duration.between(i.fechaInicio(), i.fechaFin()).getSeconds()))
              .toList();
      Long tiempoMedioSegundos =
          duraciones.isEmpty()
              ? null
              : Math.round(duraciones.stream().mapToLong(Long::longValue).average().orElse(0));

      resultado.add(
          new EstadisticasPorTestResponse(
              entry.getKey(),
              totalIntentos,
              notaMedia,
              mejorNota,
              ultimaNota,
              intentos.get(0).fechaFin(),
              tendencia,
              tiempoMedioSegundos,
              porcentaje(totalAciertos, totalPreguntas)));
    }
    return resultado;
  }

  private static Double notaSobre10(java.math.BigDecimal obtenida, java.math.BigDecimal maxima) {
    if (obtenida == null || maxima == null || maxima.compareTo(java.math.BigDecimal.ZERO) <= 0) {
      return null;
    }
    return redondear2(
        obtenida
            .multiply(java.math.BigDecimal.TEN)
            .divide(maxima, 4, java.math.RoundingMode.HALF_UP)
            .doubleValue());
  }

  private static Double redondear2(double valor) {
    return Math.round(valor * 100.0) / 100.0;
  }
```

#### 4. Endpoint en `EstadisticaController.java`
```java
  @GetMapping("/por-test")
  @PreAuthorize("hasRole('USER')")
  public List<EstadisticasPorTestResponse> porTest(Authentication authentication) {
    return servicio.porTestDetallado(authentication.getName());
  }
```

### Parte 2: Frontend (`/web`)

#### 1. `test.model.ts`
```ts
/** Estadísticas agregadas del usuario para un test del catálogo (GET /api/estadisticas/por-test). */
export interface EstadisticasPorTest {
  testId: number;
  intentos: number;
  notaMedia: number | null;
  mejorNota: number | null;
  ultimaNota: number | null;
  ultimaFecha: string | null;
  tendencia: number | null;
  tiempoMedioSegundos: number | null;
  porcentajeAciertos: number | null;
}
```

#### 2. `test.service.ts`
```ts
  estadisticasPorTest(): Observable<EstadisticasPorTest[]> {
    return this.http.get<EstadisticasPorTest[]>(`${environment.apiUrl}/estadisticas/por-test`);
  }
```

#### 3. `catalogo-tests-page.ts`
```ts
protected readonly estadisticas = signal<Record<number, EstadisticasPorTest>>({});

// En ngOnInit():
this.testService.estadisticasPorTest().subscribe({
  next: (lista) => {
    const mapa: Record<number, EstadisticasPorTest> = {};
    for (const e of lista) {
      mapa[e.testId] = e;
    }
    this.estadisticas.set(mapa);
  },
  error: () => {},
});

protected formatearTiempo(segundos: number | null): string {
  if (segundos == null) return '—';
  const min = Math.floor(segundos / 60);
  const seg = segundos % 60;
  return min > 0 ? `${min}m ${seg}s` : `${seg}s`;
}
```

#### 4. `catalogo-tests-page.html`
```html
@if (estadisticas()[test.id]; as est) {
  <div class="rounded-3 p-2 mb-3 small" style="background: var(--aula-crema);">
    <div class="d-flex justify-content-between mb-1">
      <span><strong>{{ est.intentos }}</strong> {{ est.intentos === 1 ? 'intento' : 'intentos' }}</span>
      <span>Media: <strong>{{ est.notaMedia ?? '—' }}</strong></span>
      @if (est.porcentajeAciertos !== null) {
        <span>Aciertos: <strong>{{ est.porcentajeAciertos }}%</strong></span>
      }
    </div>
    <div class="d-flex justify-content-between flex-wrap gap-1 text-muted">
      <span>Mejor: <strong>{{ est.mejorNota ?? '—' }}</strong></span>
      <span>
        Última: <strong>{{ est.ultimaNota ?? '—' }}</strong>
        @if (est.ultimaFecha) {
          ({{ est.ultimaFecha | date: 'd MMM' }})
        }
      </span>
      <span>Tiempo medio: <strong>{{ formatearTiempo(est.tiempoMedioSegundos) }}</strong></span>
      @if (est.tendencia !== null) {
        <span [class.text-success]="est.tendencia > 0" [class.text-danger]="est.tendencia < 0">
          {{ est.tendencia > 0 ? '▲ +' + est.tendencia : est.tendencia < 0 ? '▼ ' + est.tendencia : '= 0' }}
        </span>
      }
    </div>
  </div>
} @else {
  <p class="small text-muted fst-italic mb-3">Aún no lo has realizado</p>
}
```

---

## Usuario

Me aparecen dos errores al integrar los cambios en `/api`:
1. Error de contexto estático en `EstadisticaController.java`.
2. `Duplicate annotation: @Query` en `EstadisticaRepository.java` (y posteriormente `Cannot resolve symbol 'IntentoPorTest'`).

---

## Gemini

Ambos errores tienen una solución directa:

1. **En `EstadisticaController.java`:** estabas llamando al método usando el nombre de la clase (`EstadisticaService.porTestDetallado(...)`) en lugar de la variable inyectada `servicio`:
   ```java
   return servicio.porTestDetallado(authentication.getName());
   ```
2. **En `EstadisticaRepository.java`:** la nueva anotación `@Query(...)` de `intentosPorTest` quedó pegada entre la `@Query(...)` de `porTest` y la firma de `List<Grupo> porTest(...)`. Dejando cada `@Query` inmediatamente encima de su método y declarando el `record IntentoPorTest` dentro de la interfaz desaparecen ambos errores de compilación.

---

### Checklist de verificación para T-61
1. Comprobar en la pestaña *Network* que al abrir `/catalogo` solo hay 1 petición a `/api/estadisticas/por-test` (sin N+1).
2. Test con 0 intentos: muestra «Aún no lo has realizado».
3. Test con 1 intento: muestra intentos (`1`), media, mejor, última, fecha, tiempo medio y % aciertos, sin tendencia.
4. Test con 2+ intentos: muestra la tendencia (`▲` / `▼` / `=`) coincidiendo con `/historial` y `/estadisticas`.