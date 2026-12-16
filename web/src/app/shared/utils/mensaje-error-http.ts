import { HttpErrorResponse } from '@angular/common/http';

/** Forma del cuerpo de error del backend (RFC 9457 Problem Details). */
export interface ProblemDetail {
  status?: number;
  title?: string;
  detail?: string;
  errors?: Record<string, string>;
  /** Lista de campos inválidos que envía el backend en los 400 de validación. */
  'invalid-params'?: { campo: string; mensaje: string }[];
}

/** Errores de validación por campo, vengan como `invalid-params` o como `errors`. */
export function erroresPorCampo(error: unknown): Record<string, string> {
  const detalle = problemDetail(error);
  const resultado: Record<string, string> = { ...(detalle?.errors ?? {}) };
  for (const { campo, mensaje } of detalle?.['invalid-params'] ?? []) {
    resultado[campo] ??= mensaje;
  }
  return resultado;
}

export function problemDetail(error: unknown): ProblemDetail | null {
  if (error instanceof HttpErrorResponse && typeof error.error === 'object' && error.error) {
    return error.error as ProblemDetail;
  }
  return null;
}

/** Mensaje legible para el usuario a partir de un error HTTP. */
export function mensajeErrorHttp(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) {
    return 'Ha ocurrido un error inesperado.';
  }
  const detalle = problemDetail(error)?.detail;
  switch (error.status) {
    case 0:
      return 'No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.';
    case 400:
      return detalle ?? 'Los datos enviados no son válidos.';
    case 401:
      return 'Tu sesión ha caducado. Inicia sesión de nuevo.';
    case 403:
      return 'No tienes permisos para realizar esta acción.';
    case 404:
      return detalle ?? 'El elemento ya no existe.';
    case 409:
      return detalle ?? 'La operación entra en conflicto con los datos existentes.';
    default:
      return 'Error del servidor. Inténtalo de nuevo más tarde.';
  }
}
