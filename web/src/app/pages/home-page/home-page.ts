import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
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
  protected readonly esAdmin = inject(AuthService).esAdmin;

  protected readonly catalogo = signal<Test[]>([]);
  protected readonly estado = signal<TestEstado | null>(null);
  protected readonly realizados = signal<number | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal(false);

  protected readonly realizadosTexto = computed(() => String(this.realizados() ?? 0).padStart(2, '0'));

  ngOnInit(): void {
    this.tests.listar({ page: 0, size: this.esAdmin() ? 3 : 6 }).subscribe({
      next: (p) => {
        this.catalogo.set(p.content);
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
      this.realizaciones.historial(0, 1).subscribe({
        next: (p) => this.realizados.set(p.page.totalElements),
        error: () => {},
      });
    }
  }

  protected pad(n: number): string {
    return String(n).padStart(2, '0');
  }
}
