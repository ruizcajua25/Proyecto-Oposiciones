/**
 * Respuesta de GET /api/estadisticas (EstadisticasResponse, T-28). Solo cuenta realizaciones
 * FINALIZADA del usuario autenticado (RN-15). Los porcentajes van de 0 a 100 con un decimal y son
 * `null` cuando no hay preguntas que calcular. Las fechas llegan como ISO-8601 (Instant, UTC).
 */
export interface Estadisticas {
  resumen: ResumenEstadisticas;
  /** `null` si el usuario aún no tiene realizaciones finalizadas. */
  ultimoIntento: IntentoEstadistica | null;
  /** Hasta los 20 últimos intentos, en orden cronológico (del más antiguo al más reciente). */
  evolucion: IntentoEstadistica[];
  porEtiqueta: GrupoEstadistica[];
  porTest: GrupoEstadistica[];
}

export interface ResumenEstadisticas {
  intentosCompletados: number;
  preguntasTotales: number;
  aciertos: number;
  incorrectas: number;
  sinResponder: number;
  porcentajeAciertos: number | null;
}

/** Un intento (realización finalizada): sirve para «último intento» y para cada punto de la evolución. */
export interface IntentoEstadistica {
  realizacionId: number;
  testNombre: string;
  fecha: string;
  aciertos: number;
  preguntas: number;
  porcentaje: number | null;
}

/** Media de aciertos agrupada por etiqueta o por test. */
export interface GrupoEstadistica {
  id: number;
  nombre: string;
  realizaciones: number;
  aciertos: number;
  preguntas: number;
  porcentajeAciertos: number | null;
}
