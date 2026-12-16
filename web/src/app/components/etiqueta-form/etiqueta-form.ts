import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, input, output, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
} from '@angular/forms';
import { EtiquetaService } from '../../services/etiqueta.service';
import { Etiqueta } from '../../shared/models/etiqueta.model';
import { mensajeErrorHttp, problemDetail } from '../../shared/utils/mensaje-error-http';

export const NOMBRE_MIN = 2;
export const NOMBRE_MAX = 30;

/** Valida sobre el texto recortado, igual que hace el backend. */
function nombreValido(control: AbstractControl<string>): ValidationErrors | null {
  const longitud = (control.value ?? '').trim().length;
  if (longitud === 0) {
    return { required: true };
  }
  if (longitud < NOMBRE_MIN) {
    return { minlength: { requiredLength: NOMBRE_MIN } };
  }
  if (longitud > NOMBRE_MAX) {
    return { maxlength: { requiredLength: NOMBRE_MAX } };
  }
  return null;
}

/** Alta (sin `etiqueta`) o edición (con `etiqueta`) de una etiqueta. Hace la llamada a la API. */
@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-etiqueta-form',
  templateUrl: './etiqueta-form.html',
})
export class EtiquetaForm {
  private readonly etiquetaService = inject(EtiquetaService);

  /** Etiqueta a editar; `null` para crear una nueva. */
  readonly etiqueta = input<Etiqueta | null>(null);
  readonly guardada = output<{ etiqueta: Etiqueta; creada: boolean }>();
  readonly cancelada = output<void>();

  protected readonly nombreMax = NOMBRE_MAX;
  protected readonly guardando = signal(false);
  protected readonly errorGeneral = signal<string | null>(null);

  protected readonly form = new FormGroup({
    nombre: new FormControl('', { nonNullable: true, validators: [nombreValido] }),
  });

  constructor() {
    effect(() => {
      this.form.reset({ nombre: this.etiqueta()?.nombre ?? '' });
      this.errorGeneral.set(null);
    });
  }

  protected get nombre(): FormControl<string> {
    return this.form.controls.nombre;
  }

  protected guardar(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.guardando()) {
      return;
    }
    const nombre = this.nombre.value.trim();
    const existente = this.etiqueta();
    const peticion = existente
      ? this.etiquetaService.actualizar(existente.id, { nombre })
      : this.etiquetaService.crear({ nombre });

    this.guardando.set(true);
    this.errorGeneral.set(null);
    peticion.subscribe({
      next: (etiqueta) => {
        this.guardando.set(false);
        this.guardada.emit({ etiqueta, creada: existente === null });
      },
      error: (error: unknown) => {
        this.guardando.set(false);
        this.mostrarError(error);
      },
    });
  }

  /** Los errores del servidor sobre el nombre se pintan en el propio campo. */
  private mostrarError(error: unknown): void {
    const status = error instanceof HttpErrorResponse ? error.status : null;
    if (status === 409) {
      this.nombre.setErrors({ duplicado: mensajeErrorHttp(error) });
      this.nombre.markAsTouched();
      return;
    }
    const mensajeCampo = status === 400 ? problemDetail(error)?.errors?.['nombre'] : undefined;
    if (mensajeCampo) {
      this.nombre.setErrors({ servidor: mensajeCampo });
      this.nombre.markAsTouched();
      return;
    }
    this.errorGeneral.set(mensajeErrorHttp(error));
  }
}
