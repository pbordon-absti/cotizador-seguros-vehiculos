import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, of, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Sesion, SessionService } from './session.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(SessionService);

  /** UX8: revoca el token en el servidor; pase lo que pase (error o sin respuesta), se borra la sesión local. */
  logout(): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/api/auth/logout`, null).pipe(
      catchError(() => of(null)),
      tap(() => this.session.clear()),
    );
  }

  login(email: string, password: string): Observable<Sesion> {
    return this.http
      .post<Sesion>(`${environment.apiUrl}/api/auth/login`, { email, password })
      .pipe(tap((s) => this.session.start(s)));
  }
}
