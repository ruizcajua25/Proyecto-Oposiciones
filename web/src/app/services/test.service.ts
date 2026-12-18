import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Pagina } from '../shared/models/pagina.model';
import { 
  FiltroTests, 
  Test, 
  TestDetalle, 
  TestEstado, 
  TestRequest, 
  EstadisticasPorTest 
} from '../shared/models/test.model';

@Service()
export class TestService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/tests`;

  listar(filtro: FiltroTests): Observable<Pagina<Test>> {
    let params = new HttpParams().set('page', filtro.page).set('size', filtro.size);
    const nombre = filtro.nombre?.trim();
    if (nombre) {
      params = params.set('nombre', nombre);
    }
    if (filtro.etiquetaId != null) {
      params = params.set('etiquetaId', filtro.etiquetaId);
    }
    if (filtro.activo != null) {
      params = params.set('activo', filtro.activo);
    }
    return this.http.get<Pagina<Test>>(this.url, { params });
  }

  /** Recuento global de publicados y borradores (solo ADMIN). */
  estado(): Observable<TestEstado> {
    return this.http.get<TestEstado>(`${this.url}/estado`);
  }

  obtener(id: number): Observable<TestDetalle> {
    return this.http.get<TestDetalle>(`${this.url}/${id}`);
  }

  crear(test: TestRequest): Observable<TestDetalle> {
    return this.http.post<TestDetalle>(this.url, test);
  }

  actualizar(id: number, test: TestRequest): Observable<TestDetalle> {
    return this.http.put<TestDetalle>(`${this.url}/${id}`, test);
  }

  /** Borrado lógico: el test queda inactivo y deja de verse para los USER. */
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  estadisticasPorTest(): Observable<EstadisticasPorTest[]> {
    return this.http.get<EstadisticasPorTest[]>(`${environment.apiUrl}/estadisticas/por-test`);
  }
}
