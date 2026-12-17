export type EstadoRealizacion = 'EN_CURSO' | 'FINALIZADA';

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
}

export interface OpcionResultado {
  id: number;
  texto: string;
  seleccionada: boolean;
  correcta: boolean;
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

/** Detalle del resultado (GET /api/realizaciones/{id}). */
export interface ResultadoRealizacion {
  id: number;
  testId: number;
  estado: EstadoRealizacion;
  fechaInicio: string;
  fechaFin: string | null;
  puntuacionObtenida: number;
  puntuacionMaxima: number;
  preguntas: ResultadoPregunta[];
}
