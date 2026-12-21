import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { ModoRealizacion } from '../../shared/models/realizacion.model';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { RealizacionService } from '../../services/realizacion.service';
import { TestService } from '../../services/test.service';
import { Test, TestEstado } from '../../shared/models/test.model';

/** Inicio: «Elige un test» para el USER y «Panel de administración» para el ADMIN (Figma). */
@Component({
  imports: [RouterLink, DatePipe],
  selector: 'app-home-page',
  styleUrl: './home-page.css',
  templateUrl: './home-page.html',
})
export class HomePage implements OnInit {
  private readonly tests = inject(TestService);
  private readonly realizaciones = inject(RealizacionService);
  private readonly router = inject(Router);
  protected readonly esAdmin = inject(AuthService).esAdmin;

  protected readonly catalogo = signal<Test[]>([]);
  /** Total de tests disponibles: la vista previa solo carga una parte (catalogo). */
  protected readonly totalTests = signal(0);
  protected readonly estado = signal<TestEstado | null>(null);
  protected readonly realizados = signal<number | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal(false);
  protected readonly iniciando = signal<number | null>(null);
  protected readonly modosSeleccionados = signal<Record<number, ModoRealizacion>>({});

  protected modoDe(testId: number): ModoRealizacion {
    return this.modosSeleccionados()[testId] ?? 'PRACTICA';
  }

  protected cambiarModo(testId: number, modo: ModoRealizacion): void {
    this.modosSeleccionados.update((actual) => ({ ...actual, [testId]: modo }));
  }
  protected readonly errorIniciar = signal<string | null>(null);

  protected readonly realizadosTexto = computed(() => String(this.realizados() ?? 0).padStart(2, '0'));

  ngOnInit(): void {
    this.tests.listar({ page: 0, size: this.esAdmin() ? 3 : 6 }).subscribe({
      next: (p) => {
        this.catalogo.set(p.content);
        this.totalTests.set(p.page.totalElements);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      },
    });
    if (this.esAdmin()) {
      this.tests.estado().subscribe({ next: (e) => this.estado.set(e), error: () => {} });
    } else {
      // Solo las entregadas: las EN_CURSO no cuentan como «realizados» (T-52).
      this.realizaciones.historial(0, 1, 'FINALIZADA').subscribe({
        next: (p) => this.realizados.set(p.page.totalElements),
        error: () => {},
      });
    }
  }

  protected empezar(test: Test): void {
    if (this.iniciando() !== null) return;
    this.iniciando.set(test.id);
    this.errorIniciar.set(null);

    this.realizaciones.iniciar(test.id, this.modoDe(test.id)).subscribe({
      next: (r) => {
        this.iniciando.set(null);
        this.router.navigate(['/realizaciones', r.id], { state: { realizacion: r } });
      },
      error: (err: HttpErrorResponse) => {
        this.iniciando.set(null);
        this.errorIniciar.set(
          err.status === 409
            ? 'Este test no está disponible o no tiene preguntas.'
            : 'No se ha podido iniciar el test. Inténtalo de nuevo.',
        );
      },
    });
  }
  
  protected pad(n: number): string {
    return String(n).padStart(2, '0');
  }
}
