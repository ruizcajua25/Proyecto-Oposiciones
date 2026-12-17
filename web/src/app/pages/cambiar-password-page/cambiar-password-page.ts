import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { problemDetail } from '../../shared/utils/mensaje-error-http';

type Campo = 'passwordActual' | 'passwordNueva' | 'confirmacion';

/** Error `noCoincide` en el grupo cuando la nueva contraseña y su confirmación difieren. */
function confirmacionCoincide(grupo: AbstractControl): ValidationErrors | null {
  const nueva = grupo.get('passwordNueva')?.value;
  const confirmacion = grupo.get('confirmacion')?.value;
  return nueva === confirmacion ? null : { noCoincide: true };
}

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-cambiar-password-page',
  templateUrl: './cambiar-password-page.html',
})
export class CambiarPasswordPage {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly auth = inject(AuthService);

  // La nueva contraseña sigue las mismas reglas que CambioPasswordRequest en la API
  protected readonly form = this.fb.group(
    {
      passwordActual: ['', [Validators.required, Validators.maxLength(72)]],
      passwordNueva: [
        '',
        [
          Validators.required,
          Validators.minLength(8),
          Validators.maxLength(72),
          Validators.pattern(/^(?=.*\p{L})(?=.*\d).*$/u),
        ],
      ],
      confirmacion: ['', [Validators.required]],
    },
    { validators: confirmacionCoincide },
  );

  protected readonly enviando = signal(false);
  protected readonly cambiada = signal(false);
  protected readonly errorServidor = signal<string | null>(null);

  protected invalido(campo: Campo): boolean {
    const c = this.form.controls[campo];
    return c.invalid && (c.touched || c.dirty);
  }

  protected confirmacionDistinta(): boolean {
    const c = this.form.controls.confirmacion;
    return this.form.hasError('noCoincide') && (c.touched || c.dirty);
  }

  protected enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.errorServidor.set(null);
    this.cambiada.set(false);
    const { passwordActual, passwordNueva } = this.form.getRawValue();
    this.auth.cambiarPassword({ passwordActual, passwordNueva }).subscribe({
      next: () => {
        this.enviando.set(false);
        this.cambiada.set(true);
        this.form.reset();
      },
      error: (e: HttpErrorResponse) => {
        this.enviando.set(false);
        this.errorServidor.set(this.mensajeDeError(e));
      },
    });
  }

  private mensajeDeError(e: HttpErrorResponse): string {
    if (e.status === 0) {
      return 'No se pudo conectar con el servidor.';
    }
    // Problem Details: el texto útil viene en "detail"
    const detalle = problemDetail(e)?.detail;
    if (e.status === 400) {
      return detalle ?? 'Los datos enviados no son válidos.';
    }
    return 'Ha ocurrido un error inesperado. Inténtalo más tarde.';
  }
}
