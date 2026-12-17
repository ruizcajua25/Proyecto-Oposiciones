import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  FinalizarRealizacionRequest,
  RealizacionIniciada,
  ResultadoRealizacion,
} from '../shared/models/realizacion.model';
import { ID_REALIZACION_MOCK, mockFinalizar, mockIniciar } from './realizacion.mock';

/**
 * TODO (T-26): poner a `false` cuando T-24 (POST /api/tests/{id}/realizaciones) esté en develop.
 * Mientras sea `true`, iniciar devuelve un test de ejemplo; su finalización también se simula
 * (id negativo). En cuanto sea `false`, todo va contra la API real.
 */
export const USAR_MOCK_INICIAR = true;

@Service()
export class RealizacionService {
  private readonly http = inject(HttpClient);

  /** Crea una realización EN_CURSO o devuelve la que ya tenga el usuario (RN-10). 409 si el test está inactivo o vacío. */
  iniciar(testId: number): Observable<RealizacionIniciada> {
    if (USAR_MOCK_INICIAR) {
      return mockIniciar(testId);
    }
    return this.http.post<RealizacionIniciada>(`${environment.apiUrl}/tests/${testId}/realizaciones`, {});
  }

  /** TODO (T-26): este GET no existe aún en la API; solo se usa si se recarga sin el estado del router. */
  obtener(id: number): Observable<RealizacionIniciada> {
    return this.http.get<RealizacionIniciada>(`${environment.apiUrl}/realizaciones/${id}`);
  }

  finalizar(id: number, cuerpo: FinalizarRealizacionRequest): Observable<ResultadoRealizacion> {
    if (id === ID_REALIZACION_MOCK) {
      return mockFinalizar(id, cuerpo);
    }
    return this.http.put<ResultadoRealizacion>(
      `${environment.apiUrl}/realizaciones/${id}/finalizar`,
      cuerpo,
    );
  }
}
