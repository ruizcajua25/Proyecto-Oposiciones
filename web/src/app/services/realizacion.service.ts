import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Pagina } from '../shared/models/pagina.model';
import { RealizacionResumen, ResultadoRealizacion } from '../shared/models/realizacion.model';

@Service()
export class RealizacionService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/realizaciones`;

  historial(page: number, size: number): Observable<Pagina<RealizacionResumen>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Pagina<RealizacionResumen>>(this.url, { params });
  }

  resultado(id: number): Observable<ResultadoRealizacion> {
    return this.http.get<ResultadoRealizacion>(`${this.url}/${id}`);
  }
}
