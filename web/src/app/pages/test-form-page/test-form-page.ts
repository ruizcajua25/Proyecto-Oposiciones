import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { EtiquetaService } from '../../services/etiqueta.service';
import { TestService } from '../../services/test.service';
import { Etiqueta } from '../../shared/models/etiqueta.model';
import { erroresPorCampo, mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

export const NOMBRE_MIN = 3;
export const NOMBRE_MAX = 150;
export const DESCRIPCION_MAX = 1000;

export type EstadoTest = 'borrador' | 'publicado';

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

/**
 * «Datos del test»: alta (`/tests/nuevo`) o edición (`/tests/:id/editar`) de título, descripción,
 * estado (borrador/publicado) y etiquetas. Las preguntas y sus puntuaciones se gestionan en otra
 * tarjeta (T-19). Solo ADMIN; el backend lo exige igualmente.
 */
@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-test-form-page',
  templateUrl: './test-form-page.html',
})
export class TestFormPage implements OnInit {
  private readonly testService = inject(TestService);
  private readonly etiquetaService = inject(EtiquetaService);
  private readonly router = inject(Router);
  protected readonly esAdmin = inject(AuthService).esAdmin;

  /** Id de la ruta (`withComponentInputBinding`); ausente al crear. */
  readonly id = input<string>();

  protected readonly nombreMax = NOMBRE_MAX;
  protected readonly descripcionMax = DESCRIPCION_MAX;

  protected readonly etiquetas = signal<Etiqueta[]>([]);
  protected readonly cargando = signal(true);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly guardando = signal(false);
  protected readonly errorGeneral = signal<string | null>(null);
  protected readonly esEdicion = computed(() => this.id() !== undefined);

  protected readonly form = new FormGroup({
    nombre: new FormControl('', { nonNullable: true, validators: [nombreValido] }),
    descripcion: new FormControl('', { nonNullable: true }),
    // Como en el diseño, un test nuevo empieza siendo borrador.
    estado: new FormControl<EstadoTest>('borrador', { nonNullable: true }),
    etiquetaIds: new FormControl<number[]>([], { nonNullable: true }),
  });

  protected get nombre(): FormControl<string> {
    return this.form.controls.nombre;
  }

  protected get descripcion(): FormControl<string> {
    return this.form.controls.descripcion;
  }

  protected get estado(): FormControl<EstadoTest> {
    return this.form.controls.estado;
  }

  ngOnInit(): void {
    // Sin permisos no se pide nada: la plantilla solo muestra el aviso.
    if (this.esAdmin()) {
      this.cargarDatos();
    }
  }

  protected cargarDatos(): void {
    this.cargando.set(true);
    this.errorCarga.set(null);

    this.etiquetaService.listar().subscribe({
      next: (etiquetas) => this.etiquetas.set(etiquetas),
      error: (error: unknown) => this.errorCarga.set(mensajeErrorHttp(error)),
    });

    const id = this.id();
    if (id === undefined) {
      this.cargando.set(false);
      return;
    }
    this.testService.obtener(Number(id)).subscribe({
      next: (test) => {
        this.form.reset({
          nombre: test.nombre,
          descripcion: test.descripcion ?? '',
          estado: test.activo ? 'publicado' : 'borrador',
          etiquetaIds: test.etiquetas.map((e) => e.id),
        });
        this.cargando.set(false);
      },
      error: (error: unknown) => {
        this.errorCarga.set(mensajeErrorHttp(error));
        this.cargando.set(false);
      },
    });
  }

  protected estaMarcada(etiqueta: Etiqueta): boolean {
    return this.form.controls.etiquetaIds.value.includes(etiqueta.id);
  }

  protected alternarEtiqueta(etiqueta: Etiqueta, marcada: boolean): void {
    const control = this.form.controls.etiquetaIds;
    const sin = control.value.filter((id) => id !== etiqueta.id);
    control.setValue(marcada ? [...sin, etiqueta.id] : sin);
    control.markAsDirty();
  }

  protected guardar(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.guardando()) {
      return;
    }
    const { nombre, descripcion, estado, etiquetaIds } = this.form.getRawValue();
    const cuerpo = {
      nombre: nombre.trim(),
      descripcion: descripcion.trim() || null,
      etiquetaIds,
      activo: estado === 'publicado',
    };
    const id = this.id();
    const peticion =
      id === undefined
        ? this.testService.crear(cuerpo)
        : this.testService.actualizar(Number(id), cuerpo);

    this.guardando.set(true);
    this.errorGeneral.set(null);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        void this.router.navigate(['/tests']);
      },
      error: (error: unknown) => {
        this.guardando.set(false);
        this.mostrarError(error);
      },
    });
  }

  /** Los errores de validación del servidor se pintan en su campo; el resto, arriba. */
  private mostrarError(error: unknown): void {
    if (error instanceof HttpErrorResponse && error.status === 400) {
      const campos = erroresPorCampo(error);
      let pintado = false;
      for (const nombre of ['nombre', 'descripcion'] as const) {
        if (campos[nombre]) {
          this.form.controls[nombre].setErrors({ servidor: campos[nombre] });
          this.form.controls[nombre].markAsTouched();
          pintado = true;
        }
      }
      if (pintado) {
        return;
      }
    }
    this.errorGeneral.set(mensajeErrorHttp(error));
  }
}
