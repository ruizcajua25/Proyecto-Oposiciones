import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Etiqueta, EtiquetaRequest } from '../shared/models/etiqueta.model';

@Service()
export class EtiquetaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/etiquetas`;

  listar(): Observable<Etiqueta[]> {
    return this.http.get<Etiqueta[]>(this.url);
  }

  obtener(id: number): Observable<Etiqueta> {
    return this.http.get<Etiqueta>(`${this.url}/${id}`);
  }

  crear(etiqueta: EtiquetaRequest): Observable<Etiqueta> {
    return this.http.post<Etiqueta>(this.url, etiqueta);
  }

  actualizar(id: number, etiqueta: EtiquetaRequest): Observable<Etiqueta> {
    return this.http.put<Etiqueta>(`${this.url}/${id}`, etiqueta);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
