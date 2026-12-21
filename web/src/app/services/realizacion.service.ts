import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Pagina } from '../shared/models/pagina.model';
import {
  ComprobarPreguntaRequest,
  ComprobarPreguntaResponse,
  CorregirRepasoRequest,
  EstadoRealizacion,
  FinalizarRealizacionRequest,
  ModoRealizacion,
  RealizacionIniciada,
  RealizacionResumen,
  RepasoRealizacion,
  ResultadoRealizacion,
  ResultadoRepaso,
} from '../shared/models/realizacion.model';

@Injectable({ providedIn: 'root' })
export class RealizacionService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/realizaciones`;
  private readonly testsUrl = `${environment.apiUrl}/tests`;

  iniciar(testId: number, modo: ModoRealizacion = 'PRACTICA'): Observable<RealizacionIniciada> {
    return this.http.post<RealizacionIniciada>(
      `${this.testsUrl}/${testId}/realizaciones`,
      { modo },
    );
  }

  obtenerEnCurso(id: number): Observable<RealizacionIniciada> {
    return this.http.get<RealizacionIniciada>(`${this.baseUrl}/${id}/en-curso`);
  }

  historial(
    page = 0,
    size = 10,
    estado?: EstadoRealizacion,
  ): Observable<Pagina<RealizacionResumen>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    return this.http.get<Pagina<RealizacionResumen>>(this.baseUrl, { params });
  }

  detalle(id: number): Observable<ResultadoRealizacion> {
    return this.http.get<ResultadoRealizacion>(`${this.baseUrl}/${id}`);
  }

  finalizar(id: number, body: FinalizarRealizacionRequest): Observable<ResultadoRealizacion> {
    return this.http.put<ResultadoRealizacion>(`${this.baseUrl}/${id}/finalizar`, body);
  }

  comprobarPregunta(
    realizacionId: number,
    body: ComprobarPreguntaRequest,
  ): Observable<ComprobarPreguntaResponse> {
    return this.http.post<ComprobarPreguntaResponse>(
      `${this.baseUrl}/${realizacionId}/comprobar`,
      body,
    );
  }

  obtenerRepaso(id: number): Observable<RepasoRealizacion> {
    return this.http.get<RepasoRealizacion>(`${this.baseUrl}/${id}/repaso`);
  }

  corregirRepaso(id: number, body: CorregirRepasoRequest): Observable<ResultadoRepaso> {
    return this.http.post<ResultadoRepaso>(`${this.baseUrl}/${id}/repaso/corregir`, body);
  }
}