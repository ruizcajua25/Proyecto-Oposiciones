import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import {
  AbstractControl,
  FormArray,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import {
  PreguntaRequest,
  PreguntaResponse,
  RespuestaResponse,
} from '../../core/models/pregunta.model/pregunta.model';
import { PreguntaService } from '../../core/services/pregunta.service';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

const MAX_RESPUESTAS = 6;

type RespuestaForm = FormGroup<{
  id: FormControl<number | null>;
  texto: FormControl<string>;
  correcta: FormControl<boolean>;
  orden: FormControl<number>;
}>;

function textoNoVacio(control: AbstractControl<string>): ValidationErrors | null {
  return control.value.trim().length > 0 ? null : { required: true };
}

function validarRespuestas(control: AbstractControl): ValidationErrors | null {
  const respuestas = control as FormArray<RespuestaForm>;
  const errores: ValidationErrors = {};
  if (respuestas.length < 2) {
    errores['minimoRespuestas'] = true;
  }
  if (respuestas.length > MAX_RESPUESTAS) {
    errores['maximoRespuestas'] = true;
  }
  const correctas = respuestas.controls.filter((respuesta) => respuesta.controls.correcta.value).length;
  if (correctas !== 1) {
    errores['respuestaCorrecta'] = true;
  }
  return Object.keys(errores).length > 0 ? errores : null;
}

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-pregunta-form-page',
  templateUrl: './pregunta-form-page.html',
  styleUrl: './pregunta-form-page.css',
})
export class PreguntaFormPage implements OnInit {
  private readonly preguntaService = inject(PreguntaService);
  private readonly router = inject(Router);

  readonly id = input<string>();
  protected readonly esEdicion = computed(() => this.id() !== undefined);
  protected readonly cargando = signal(false);
  protected readonly guardando = signal(false);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly errorGeneral = signal<string | null>(null);

  protected readonly form = new FormGroup({
    enunciado: new FormControl('', {
      nonNullable: true,
      validators: [textoNoVacio, Validators.maxLength(1000)],
    }),
    respuestas: new FormArray<RespuestaForm>([], { validators: [validarRespuestas] }),
  });

  protected get respuestas(): FormArray<RespuestaForm> {
    return this.form.controls.respuestas;
  }

  ngOnInit(): void {
    const id = this.id();
    if (id === undefined) {
      this.agregarRespuesta();
      this.agregarRespuesta();
      return;
    }
    this.cargar(Number(id));
  }

  protected cargar(id = Number(this.id())): void {
    this.cargando.set(true);
    this.errorCarga.set(null);
    this.preguntaService.obtenerPorId(id).subscribe({
      next: (pregunta) => {
        this.form.controls.enunciado.setValue(pregunta.enunciado);
        this.respuestas.clear();
        for (const respuesta of pregunta.respuestas) {
          this.respuestas.push(this.crearRespuesta(respuesta));
        }
        this.cargando.set(false);
      },
      error: (error: unknown) => {
        this.errorCarga.set(mensajeErrorHttp(error));
        this.cargando.set(false);
      },
    });
  }

  protected agregarRespuesta(): void {
    if (this.respuestas.length < MAX_RESPUESTAS) {
      this.respuestas.push(this.crearRespuesta());
    }
  }

  protected quitarRespuesta(indice: number): void {
    this.respuestas.removeAt(indice);
    this.respuestas.markAsTouched();
  }

  protected guardar(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.guardando()) {
      return;
    }

    const valores = this.form.getRawValue();
    const payload: PreguntaRequest = {
      enunciado: valores.enunciado.trim(),
      respuestas: valores.respuestas.map((respuesta) => ({
        id: respuesta.id,
        texto: respuesta.texto.trim(),
        correcta: respuesta.correcta,
        orden: respuesta.orden,
      })),
    };
    const id = this.id();
    const peticion = id === undefined
      ? this.preguntaService.crear(payload)
      : this.preguntaService.actualizar(Number(id), payload);

    this.guardando.set(true);
    this.errorGeneral.set(null);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        void this.router.navigate(['/preguntas']);
      },
      error: (error: unknown) => {
        this.guardando.set(false);
        this.errorGeneral.set(mensajeErrorHttp(error));
        if (error instanceof HttpErrorResponse && error.status === 404) {
          this.errorCarga.set(mensajeErrorHttp(error));
        }
      },
    });
  }

  private crearRespuesta(respuesta?: RespuestaResponse): RespuestaForm {
    return new FormGroup({
      id: new FormControl<number | null>(respuesta?.id ?? null),
      texto: new FormControl(respuesta?.texto ?? '', {
        nonNullable: true,
        validators: [textoNoVacio, Validators.maxLength(500)],
      }),
      correcta: new FormControl(respuesta?.correcta ?? false, { nonNullable: true }),
      orden: new FormControl(respuesta?.orden ?? this.respuestas.length + 1, {
        nonNullable: true,
        validators: [Validators.required, Validators.min(1)],
      }),
    });
  }
}