import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { Menu } from './components/menu/menu';
import { AuthService } from './core/services/auth.service';

@Component({
  imports: [Menu, RouterOutlet, RouterLink],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly esAdmin = computed(() => this.auth.rol() === 'ADMIN');
}
