import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Pagina } from '../shared/models/pagina.model';
import {
  CorregirRepasoRequest,
  EstadoRealizacion,
  FinalizarRealizacionRequest,
  RealizacionIniciada,
  RealizacionResumen,
  RepasoRealizacion,
  ResultadoRealizacion,
  ResultadoRepaso,
} from '../shared/models/realizacion.model';

@Service()
export class RealizacionService {
  private readonly http = inject(HttpClient);

  /** Crea una realización EN_CURSO o devuelve la que ya tenga el usuario (RN-10). 409 si el test está inactivo o vacío. */
  iniciar(testId: number): Observable<RealizacionIniciada> {
    return this.http
      .post<RespuestaInicioApi>(`${environment.apiUrl}/tests/${testId}/realizaciones`, {})
      .pipe(map((respuesta) => this.adaptarInicio(respuesta)));
  }

  /** Recupera una realización EN_CURSO propia para reanudarla tras una recarga (RN-11). */
  obtener(id: number): Observable<RealizacionIniciada> {
    return this.http
      .get<RespuestaInicioApi>(`${environment.apiUrl}/realizaciones/${id}/en-curso`)
      .pipe(map((respuesta) => this.adaptarInicio(respuesta)));
  }

  private adaptarInicio(respuesta: RespuestaInicioApi): RealizacionIniciada {
    return {
      id: respuesta.id,
      testId: respuesta.testId,
      testNombre: respuesta.testNombre,
      estado: respuesta.estado,
      fechaInicio: respuesta.fechaInicio,
      preguntas: respuesta.preguntas.map((pregunta) => ({
        id: pregunta.id,
        enunciado: pregunta.enunciado,
        orden: pregunta.orden,
        puntuacion: pregunta.puntuacion,
        multiple: pregunta.multiple,
        opciones: pregunta.opciones,
      })),
    };
  }

  finalizar(id: number, cuerpo: FinalizarRealizacionRequest): Observable<ResultadoRealizacion> {
    return this.http.put<ResultadoRealizacion>(
      `${environment.apiUrl}/realizaciones/${id}/finalizar`,
      cuerpo,
    );
  }

  /** Preguntas falladas de una realización; el endpoint no revela sus soluciones. */
  obtenerRepaso(id?: number): Observable<RepasoRealizacion> {
    return this.http.get<RepasoRealizacion>(this.urlRepaso(id));
  }

  /** Corrección efímera del repaso, sin persistir una nueva realización. */
  corregirRepaso(id: number | undefined, cuerpo: CorregirRepasoRequest): Observable<ResultadoRepaso> {
    return this.http.post<ResultadoRepaso>(`${this.urlRepaso(id)}/corregir`, cuerpo);
  }

  /** Sin id es el repaso global (T-64); con id, el de esa realización (T-41). */
  private urlRepaso(id?: number): string {
    const base = `${environment.apiUrl}/realizaciones`;
    return id === undefined ? `${base}/repaso` : `${base}/${id}/repaso`;
  }


  /** Historial paginado del usuario (T-27). */
  historial(
    page: number,
    size: number,
    estado?: EstadoRealizacion,
  ): Observable<Pagina<RealizacionResumen>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) {
      params = params.set('estado', estado);
    }
    return this.http.get<Pagina<RealizacionResumen>>(`${environment.apiUrl}/realizaciones`, { params });
  }

  /** Detalle del resultado de una realización ya finalizada (T-27). */
  resultado(id: number): Observable<ResultadoRealizacion> {
    return this.http.get<ResultadoRealizacion>(`${environment.apiUrl}/realizaciones/${id}`);
  }
}
/** Contrato de inicio/recuperación del API; se adapta al modelo usado por la pantalla. */
interface RespuestaInicioApi {
  id: number;
  testId: number;
  testNombre: string;
  testDescripcion: string | null;
  estado: 'EN_CURSO' | 'FINALIZADA';
  fechaInicio: string;
  puntuacionMaxima: number;
  preguntas: {
    id: number;
    enunciado: string;
    orden: number;
    puntuacion: number;
    multiple: boolean;
    opciones: { id: number; texto: string; orden: number }[];
  }[];
}
