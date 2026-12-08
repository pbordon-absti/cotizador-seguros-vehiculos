import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Sesion, SessionService } from './session.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(SessionService);

  login(email: string, password: string): Observable<Sesion> {
    return this.http
      .post<Sesion>(`${environment.apiUrl}/api/auth/login`, { email, password })
      .pipe(tap((s) => this.session.start(s)));
  }
}
