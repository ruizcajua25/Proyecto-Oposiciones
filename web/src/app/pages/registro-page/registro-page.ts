import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-registro-page',
  templateUrl: './registro-page.html',
})
export class RegistroPage {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  // Mismas reglas que RegistroRequest en la API
  protected readonly form = this.fb.group({
    username: [
      '',
      [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(50),
        Validators.pattern(/^[A-Za-z0-9._-]*$/),
      ],
    ],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    password: [
      '',
      [
        Validators.required,
        Validators.minLength(8),
        Validators.maxLength(72),
        Validators.pattern(/^(?=.*\p{L})(?=.*\d).*$/u),
      ],
    ],
  });

  protected readonly verPassword = signal(false);
  protected readonly enviando = signal(false);
  protected readonly errorServidor = signal<string | null>(null);

  protected invalido(campo: 'username' | 'email' | 'password'): boolean {
    const c = this.form.controls[campo];
    return c.invalid && (c.touched || c.dirty);
  }

  protected enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.errorServidor.set(null);
    this.auth.registrar(this.form.getRawValue()).subscribe({
      next: () => this.router.navigate(['/login'], { queryParams: { registrado: true } }),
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
    const detalle = (e.error as { detail?: string } | null)?.detail;
    if (e.status === 409 && detalle) {
      return detalle;
    }
    if (e.status === 400) {
      return 'Los datos enviados no son válidos. Revísalos e inténtalo de nuevo.';
    }
    return 'Ha ocurrido un error inesperado. Inténtalo más tarde.';
  }
}
