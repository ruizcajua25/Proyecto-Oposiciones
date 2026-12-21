import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  PageResponse,
  PreguntaRequest,
  PreguntaResponse,
} from '../models/pregunta.model/pregunta.model';

/** Ordenaciones del listado de preguntas y su valor para el parámetro `sort` de la API. */
export const ORDENES_PREGUNTAS = {
  antiguas: 'id',
  recientes: 'fechaCreacion,desc',
  masTests: 'numeroTests,desc',
  menosTests: 'numeroTests,asc',
} as const;

export type OrdenPreguntas = keyof typeof ORDENES_PREGUNTAS;

/** Filtros del listado de preguntas: fechas en formato `yyyy-MM-dd`, ambas incluidas. */
export interface FiltroPreguntas {
  texto?: string;
  desde?: string | null;
  hasta?: string | null;
  orden?: OrdenPreguntas;
  page?: number;
  size?: number;
}

@Injectable({
  providedIn: 'root',
})
export class PreguntaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/preguntas`;

  listar(filtro: FiltroPreguntas = {}): Observable<PageResponse<PreguntaResponse>> {
    let params = new HttpParams()
      .set('page', (filtro.page ?? 0).toString())
      .set('size', (filtro.size ?? 10).toString());
    if (filtro.texto) {
      params = params.set('texto', filtro.texto);
    }
    if (filtro.desde) {
      params = params.set('desde', filtro.desde);
    }
    if (filtro.hasta) {
      params = params.set('hasta', filtro.hasta);
    }
    if (filtro.orden && filtro.orden !== 'antiguas') {
      params = params.set('sort', ORDENES_PREGUNTAS[filtro.orden]);
    }

    return this.http.get<PageResponse<PreguntaResponse>>(this.baseUrl, { params });
  }

  obtenerPorId(id: number): Observable<PreguntaResponse> {
    return this.http.get<PreguntaResponse>(`${this.baseUrl}/${id}`);
  }

  crear(payload: PreguntaRequest): Observable<PreguntaResponse> {
    return this.http.post<PreguntaResponse>(this.baseUrl, payload);
  }

  actualizar(id: number, payload: PreguntaRequest): Observable<PreguntaResponse> {
    return this.http.put<PreguntaResponse>(`${this.baseUrl}/${id}`, payload);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}