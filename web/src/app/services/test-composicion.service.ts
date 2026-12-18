import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PageResponse, PreguntaResponse } from '../core/models/pregunta.model/pregunta.model';
import {
  PreguntaBanco,
  PreguntaComposicionRequest,
  TestComposicion,
} from '../shared/models/test-composicion.model';

@Service()
export class TestComposicionService {
  private readonly http = inject(HttpClient);

  obtener(testId: number): Observable<TestComposicion> {
    return this.http.get<TestComposicion>(this.url(testId));
  }

  guardar(testId: number, preguntas: PreguntaComposicionRequest[]): Observable<TestComposicion> {
    return this.http.put<TestComposicion>(this.url(testId), preguntas);
  }

  /** Banco de preguntas, cada una con el número de tests en que ya está asociada. */
  listarPreguntasDisponibles(): Observable<PreguntaBanco[]> {
    return this.http
      .get<PageResponse<PreguntaResponse>>(`${environment.apiUrl}/preguntas`, {
        params: { page: 0, size: 1000, sort: 'id' },
      })
      .pipe(
        map((pagina) =>
          pagina.content.map(({ id, enunciado, numeroTests }) => ({ id, enunciado, numeroTests })),
        ),
      );
  }

  private url(testId: number): string {
    return `${environment.apiUrl}/tests/${testId}/preguntas`;
  }
}
