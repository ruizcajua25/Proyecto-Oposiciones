import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface RegistroRequest {
  username: string;
  email: string;
  password: string;
}

export interface Usuario {
  id: number;
  username: string;
  email: string;
  rol: 'USER' | 'ADMIN';
  fechaCreacion: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  registrar(datos: RegistroRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${environment.apiUrl}/auth/register`, datos);
  }
}
