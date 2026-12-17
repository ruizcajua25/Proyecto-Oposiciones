import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable, of } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  PreguntaBanco,
  PreguntaComposicionRequest,
  TestComposicion,
} from '../shared/models/test-composicion.model';

const PREGUNTAS_MOCK: PreguntaBanco[] = [
  '¿Cuál es la forma política del Estado español?',
  '¿En qué año se aprobó la Constitución Española vigente?',
  '¿Quién designa al Defensor del Pueblo?',
  '¿Cuántos miembros componen el Tribunal Constitucional?',
  '¿Cuál es la duración del mandato del Congreso de los Diputados?',
  '¿A quién corresponde la soberanía nacional?',
  '¿Qué título de la Constitución regula la Corona?',
  '¿Qué órgano ejerce la potestad legislativa del Estado?',
].map((enunciado, i) => ({ id: i + 1, enunciado }));

@Service()
export class TestComposicionService {
  private readonly http = inject(HttpClient);

  obtener(testId: number): Observable<TestComposicion> {
    return this.http.get<TestComposicion>(this.url(testId));
  }

  guardar(testId: number, preguntas: PreguntaComposicionRequest[]): Observable<TestComposicion> {
    return this.http.put<TestComposicion>(this.url(testId), preguntas);
  }

  // TODO (T-19): conectar con GET /api/preguntas cuando T-21 esté fusionada
  listarPreguntasDisponibles(): Observable<PreguntaBanco[]> {
    return of(PREGUNTAS_MOCK);
  }

  private url(testId: number): string {
    return `${environment.apiUrl}/tests/${testId}/preguntas`;
  }
}
