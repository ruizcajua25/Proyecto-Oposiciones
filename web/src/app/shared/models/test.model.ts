import { Etiqueta } from './etiqueta.model';

/** Elemento del listado (GET /api/tests). */
export interface Test {
  id: number;
  nombre: string;
  descripcion: string | null;
  activo: boolean;
  etiquetas: Etiqueta[];
  /** Última modificación o, si nunca se editó, fecha de creación (ISO 8601). */
  fechaEdicion: string;
}

/** Recuento global por estado (GET /api/tests/estado, solo ADMIN). */
export interface TestEstado {
  total: number;
  publicados: number;
  borradores: number;
}

/** Detalle (GET /api/tests/{id}, y respuesta de POST/PUT). */
export interface TestDetalle extends Omit<Test, 'fechaEdicion'> {
  creadoPor: string;
  fechaCreacion: string;
  fechaModificacion: string | null;
  numeroPreguntas: number;
  puntuacionMaxima: number;
}

/** Cuerpo de alta/edición (POST/PUT /api/tests). */
export interface TestRequest {
  nombre: string;
  descripcion: string | null;
  etiquetaIds: number[];
  /** Publicado (`true`) o borrador (`false`). Si se omite: en el alta, activo; en la edición, no cambia. */
  activo?: boolean;
}

/** Filtros y paginación del listado. `activo` solo lo respeta el backend para ADMIN. */
export interface FiltroTests {
  nombre?: string;
  etiquetaId?: number | null;
  activo?: boolean | null;
  page: number;
  size: number;
}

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