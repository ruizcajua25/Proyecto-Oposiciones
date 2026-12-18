import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Estadisticas } from '../shared/models/estadisticas.model';

@Service()
export class EstadisticaService {
  private readonly http = inject(HttpClient);

  /** Estadísticas agregadas del usuario autenticado (T-28). */
  obtener(): Observable<Estadisticas> {
    return this.http.get<Estadisticas>(`${environment.apiUrl}/estadisticas`);
  }

}
