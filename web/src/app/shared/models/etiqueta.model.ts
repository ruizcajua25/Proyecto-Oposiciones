export interface Etiqueta {
  id: number;
  nombre: string;
}

/** Cuerpo de alta/edición (POST/PUT /api/etiquetas). */
export interface EtiquetaRequest {
  nombre: string;
}
