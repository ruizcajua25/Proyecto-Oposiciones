import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  PageResponse,
  PreguntaRequest,
  PreguntaResponse,
} from '../models/pregunta.model/pregunta.model';

@Injectable({
  providedIn: 'root',
})
export class PreguntaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/preguntas`;

  listar(page = 0, size = 10): Observable<PageResponse<PreguntaResponse>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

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