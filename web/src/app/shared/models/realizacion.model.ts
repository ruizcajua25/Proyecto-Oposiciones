export type EstadoRealizacion = 'EN_CURSO' | 'FINALIZADA';
export type ModoRealizacion = 'PRACTICA' | 'SIMULACRO';

/** Fila del historial (GET /api/realizaciones). */
export interface RealizacionResumen {
  id: number;
  testId: number;
  testNombre: string;
  estado: EstadoRealizacion;
  fechaInicio: string;
  fechaFin: string | null;
  puntuacionObtenida: number | null;
  puntuacionMaxima: number | null;
  modo: ModoRealizacion;
  tiempoUtilizadoSegundos: number | null;
}

/** Opción de una pregunta ya corregida, con lo que marcó el usuario y la solución. */
export interface OpcionResultado {
  id: number;
  texto: string;
  seleccionada: boolean;
  correcta: boolean;
}

/** Opción de respuesta tal y como llega al realizar el test: nunca incluye `correcta` (RN-11). */
export interface OpcionRespuesta {
  id: number;
  texto: string;
  orden: number;
}

/**
 * Pregunta de una realización en curso.
 * TODO (T-26): `multiple` es el contrato propuesto para T-24 (true si la pregunta tiene varias
 * correctas). Si el backend no lo envía, se trata como respuesta única (radio).
 */
export interface PreguntaRealizacion {
  id: number;
  enunciado: string;
  orden: number;
  puntuacion: number;
  multiple: boolean;
  opciones: OpcionRespuesta[];
}

/** POST /api/tests/{id}/realizaciones (T-24). TODO (T-26): confirmar los nombres con el DTO real. */
export interface RealizacionIniciada {
  id: number;
  testId: number;
  testNombre: string;
  estado: EstadoRealizacion;
  modo: ModoRealizacion;
  tiempoLimiteSegundos: number | null;
  fechaInicio: string;
  preguntas: PreguntaRealizacion[];
}

/** Cuerpo de PUT /api/realizaciones/{id}/finalizar. Lista vacía = pregunta en blanco. */
export interface RespuestaPreguntaRequest {
  preguntaId: number;
  respuestaIds: number[];
}

export interface FinalizarRealizacionRequest {
  respuestas: RespuestaPreguntaRequest[];
}

/** Cuerpo y respuesta de POST /api/realizaciones/{id}/comprobar (solo modo PRACTICA). */
export interface ComprobarPreguntaRequest {
  preguntaId: number;
  respuestaIds: number[];
}

export interface ComprobarPreguntaResponse {
  preguntaId: number;
  correcta: boolean;
  respuestasCorrectas: number[];
}

export interface ResultadoPregunta {
  preguntaId: number;
  enunciado: string;
  correcta: boolean;
  puntuacionObtenida: number;
  puntuacionMaxima: number;
  respuestasSeleccionadas: number[];
  respuestasCorrectas: number[];
  opciones: OpcionResultado[];
}

/** Respuesta de PUT /api/realizaciones/{id}/finalizar (ResultadoRealizacionResponse). */
export interface ResultadoRealizacion {
  id: number;
  testId: number;
  estado: EstadoRealizacion;
  modo: ModoRealizacion;
  tiempoUtilizadoSegundos: number | null;
  fechaInicio: string;
  fechaFin: string | null;
  puntuacionObtenida: number;
  puntuacionMaxima: number;
  preguntas: ResultadoPregunta[];
}



/** GET /realizaciones/{id}/repaso: no expone las respuestas correctas. */
export interface RepasoRealizacion {
  realizacionId?: number;
  testId?: number;
  testNombre?: string;
  preguntas: PreguntaRepaso[];
}
export interface PreguntaRepaso {
  id: number;
  enunciado: string;
  multiple: boolean;
  respuestas: OpcionRespuesta[];
}
export interface CorregirRepasoRequest {
  respuestas: RespuestaPreguntaRequest[];
}
export interface ResultadoRepaso {
  aciertos: number;
  fallos: number;
  preguntas: PreguntaRepasoCorregida[];
}
export interface PreguntaRepasoCorregida {
  preguntaId: number;
  enunciado: string;
  correcta: boolean;
  respuestasSeleccionadas: number[];
  opciones: { id: number; texto: string; seleccionada: boolean; correcta: boolean }[];
}

