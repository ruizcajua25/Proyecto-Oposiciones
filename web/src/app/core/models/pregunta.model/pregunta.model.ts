export interface RespuestaResponse {
  id: number;
  texto: string;
  correcta: boolean;
  orden: number;
}

/** Test en el que está asociada una pregunta (solo informativo). */
export interface TestAsociado {
  id: number;
  nombre: string;
}

export interface PreguntaResponse {
  id: number;
  enunciado: string;
  fechaCreacion: string;
  respuestas: RespuestaResponse[];
  numeroTests: number;
  tests: TestAsociado[];
}

export interface RespuestaRequest {
  id: number | null;
  texto: string;
  correcta: boolean;
  orden: number;
}

export interface PreguntaRequest {
  enunciado: string;
  respuestas: RespuestaRequest[];
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number; // página actual (empieza en 0)
  size: number;
  first: boolean;
  last: boolean;
}