import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Pagina } from '../shared/models/pagina.model';
import {
  CorregirRepasoRequest,
  FinalizarRealizacionRequest,
  RealizacionIniciada,
  RealizacionResumen,
  RepasoRealizacion,
  ResultadoRealizacion,
  ResultadoRepaso,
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

  /** Preguntas falladas de una realización; el endpoint no revela sus soluciones. */
  obtenerRepaso(id: number): Observable<RepasoRealizacion> {
    return this.http.get<RepasoRealizacion>(`${environment.apiUrl}/realizaciones/${id}/repaso`);
  }

  /** Corrección efímera del repaso, sin persistir una nueva realización. */
  corregirRepaso(id: number, cuerpo: CorregirRepasoRequest): Observable<ResultadoRepaso> {
    return this.http.post<ResultadoRepaso>(
      `${environment.apiUrl}/realizaciones/${id}/repaso/corregir`, cuerpo,
    );
  }


  /** Historial paginado del usuario (T-27). */
  historial(page: number, size: number): Observable<Pagina<RealizacionResumen>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Pagina<RealizacionResumen>>(`${environment.apiUrl}/realizaciones`, { params });
  }

  /** Detalle del resultado de una realización ya finalizada (T-27). */
  resultado(id: number): Observable<ResultadoRealizacion> {
    return this.http.get<ResultadoRealizacion>(`${environment.apiUrl}/realizaciones/${id}`);
  }
}
