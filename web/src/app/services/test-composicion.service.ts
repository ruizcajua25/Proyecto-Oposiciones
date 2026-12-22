import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PageResponse, PreguntaResponse } from '../core/models/pregunta.model/pregunta.model';
import {
  PaginaBanco,
  PreguntaComposicionRequest,
  TestComposicion,
} from '../shared/models/test-composicion.model';

export const TAMANO_PAGINA_BANCO = 20;

@Service()
export class TestComposicionService {
  private readonly http = inject(HttpClient);

  obtener(testId: number): Observable<TestComposicion> {
    return this.http.get<TestComposicion>(this.url(testId));
  }

  guardar(testId: number, preguntas: PreguntaComposicionRequest[]): Observable<TestComposicion> {
    return this.http.put<TestComposicion>(this.url(testId), preguntas);
  }

  /**
   * Una página del banco de preguntas (GET /api/preguntas), filtrada por enunciado en el servidor.
   * Las más recientes primero, para que una pregunta recién creada salga arriba.
   */
  listarPreguntasDisponibles(texto: string, pagina: number): Observable<PaginaBanco> {
    let params = new HttpParams()
      .set('page', pagina)
      .set('size', TAMANO_PAGINA_BANCO)
      .set('sort', 'id,desc');
    if (texto.trim()) {
      params = params.set('texto', texto.trim());
    }
    return this.http
      .get<PageResponse<PreguntaResponse>>(`${environment.apiUrl}/preguntas`, { params })
      .pipe(
        map((respuesta) => ({
          preguntas: respuesta.content.map(({ id, enunciado, numeroTests }) => ({
            id,
            enunciado,
            numeroTests,
          })),
          hayMas: !respuesta.last,
        })),
      );
  }

  private url(testId: number): string {
    return `${environment.apiUrl}/tests/${testId}/preguntas`;
  }
}
