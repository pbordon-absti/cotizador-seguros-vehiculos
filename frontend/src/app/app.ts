import { Component, inject, signal } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';
import { SessionService } from './core/auth/session.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('Cotizador de seguros');
  protected readonly session = inject(SessionService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** UX8: revoca el token en el servidor, borra la sesión del navegador y vuelve al ingreso. */
  protected cerrarSesion(): void {
    this.auth.logout().subscribe({ complete: () => void this.router.navigateByUrl('/login') });
  }
}
