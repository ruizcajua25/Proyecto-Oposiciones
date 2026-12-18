import { RouterLink } from '@angular/router';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { EtiquetaForm } from '../../components/etiqueta-form/etiqueta-form';
import { EtiquetaService } from '../../services/etiqueta.service';
import { Etiqueta } from '../../shared/models/etiqueta.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

/**
 * Listado de etiquetas para cualquier usuario autenticado; ADMIN además puede crear, editar y
 * borrar (con confirmación).
 */
@Component({
  imports: [EtiquetaForm, RouterLink],
  selector: 'app-etiquetas-page',
  templateUrl: './etiquetas-page.html',
})
export class EtiquetasPage implements OnInit {
  private readonly etiquetaService = inject(EtiquetaService);
  protected readonly esAdmin = inject(AuthService).esAdmin;

  protected readonly etiquetas = signal<Etiqueta[]>([]);
  protected readonly cargando = signal(false);
  protected readonly errorCarga = signal<string | null>(null);

  /** `true` mientras el formulario está abierto (alta si `enEdicion` es null). */
  protected readonly formAbierto = signal(false);
  protected readonly enEdicion = signal<Etiqueta | null>(null);

  protected readonly confirmandoId = signal<number | null>(null);
  protected readonly borrandoId = signal<number | null>(null);

  protected readonly exito = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);

  protected readonly vacio = computed(
    () => !this.cargando() && !this.errorCarga() && this.etiquetas().length === 0,
  );

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.errorCarga.set(null);
    this.etiquetaService.listar().subscribe({
      next: (etiquetas) => {
        this.etiquetas.set(etiquetas);
        this.cargando.set(false);
      },
      error: (error: unknown) => {
        this.errorCarga.set(mensajeErrorHttp(error));
        this.cargando.set(false);
      },
    });
  }

  protected nueva(): void {
    this.limpiarMensajes();
    this.confirmandoId.set(null);
    this.enEdicion.set(null);
    this.formAbierto.set(true);
  }

  protected editar(etiqueta: Etiqueta): void {
    this.limpiarMensajes();
    this.confirmandoId.set(null);
    this.enEdicion.set(etiqueta);
    this.formAbierto.set(true);
  }

  protected cerrarForm(): void {
    this.formAbierto.set(false);
    this.enEdicion.set(null);
  }

  protected alGuardar(resultado: { etiqueta: Etiqueta; creada: boolean }): void {
    this.cerrarForm();
    this.exito.set(
      resultado.creada
        ? `Etiqueta «${resultado.etiqueta.nombre}» creada.`
        : `Etiqueta «${resultado.etiqueta.nombre}» actualizada.`,
    );
    this.cargar();
  }

  protected pedirConfirmacion(etiqueta: Etiqueta): void {
    this.limpiarMensajes();
    this.cerrarForm();
    this.confirmandoId.set(etiqueta.id);
  }

  protected cancelarConfirmacion(): void {
    this.confirmandoId.set(null);
  }

  protected borrar(etiqueta: Etiqueta): void {
    if (this.borrandoId() !== null) {
      return;
    }
    this.borrandoId.set(etiqueta.id);
    this.etiquetaService.eliminar(etiqueta.id).subscribe({
      next: () => {
        this.borrandoId.set(null);
        this.confirmandoId.set(null);
        this.exito.set(`Etiqueta «${etiqueta.nombre}» eliminada.`);
        this.cargar();
      },
      error: (error: unknown) => {
        this.borrandoId.set(null);
        this.confirmandoId.set(null);
        this.errorAccion.set(mensajeErrorHttp(error));
        // Si ya no existía (404) conviene refrescar la lista.
        this.cargar();
      },
    });
  }

  private limpiarMensajes(): void {
    this.exito.set(null);
    this.errorAccion.set(null);
  }
}
