/** Elemento del banco de preguntas (ENTIDADES.md §3.4). */
export interface PreguntaBanco {
  id: number;
  enunciado: string;
  /** En cuántos tests está ya asociada la pregunta. */
  numeroTests: number;
}

export interface PreguntaComposicion {
  preguntaId: number;
  enunciado: string;
  puntuacion: number;
  orden: number;
}

/** GET y PUT /api/tests/{testId}/preguntas */
export interface TestComposicion {
  testId: number;
  nombreTest: string;
  bloqueado: boolean;
  puntuacionTotal: number;
  preguntas: PreguntaComposicion[];
}

/** Elemento del cuerpo del PUT. */
export type PreguntaComposicionRequest = Omit<PreguntaComposicion, 'enunciado'>;
