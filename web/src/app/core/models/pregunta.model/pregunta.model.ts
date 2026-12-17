export interface RespuestaResponse {
  id: number;
  texto: string;
  correcta: boolean;
  orden: number;
}

export interface PreguntaResponse {
  id: number;
  enunciado: string;
  fechaCreacion: string;
  respuestas: RespuestaResponse[];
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