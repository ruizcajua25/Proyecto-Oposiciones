import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

/** Marcador de posición: el login real llega con T-11. */
@Component({
  imports: [RouterLink],
  selector: 'app-login-page',
  template: `
    <main class="container py-5" style="max-width: 480px">
      <h1 class="h3 mb-4">Iniciar sesión</h1>
      @if (registrado) {
        <div class="alert alert-success" role="status">
          Cuenta creada correctamente. Ya puedes iniciar sesión.
        </div>
      }
      <p>El formulario de acceso llegará con la tarea T-11.</p>
      <a routerLink="/registro">Crear cuenta</a>
    </main>
  `,
})
export class LoginPage {
  protected readonly registrado = inject(ActivatedRoute).snapshot.queryParamMap.has('registrado');
}
