import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, from, of, switchMap, throwError } from 'rxjs';
import { errorComoJson } from '../../shared/descarga';
import { SessionService } from './session.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const session = inject(SessionService);
  const router = inject(Router);
  const token = session.token();
  const outgoing = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;
  return next(outgoing).pipe(
    catchError((err: unknown) => {
      // Las descargas (responseType 'blob') reciben el error JSON como Blob: se lee antes de decidir.
      const leido =
        err instanceof HttpErrorResponse && err.error instanceof Blob
          ? from(errorComoJson(err))
          : of(err);
      return leido.pipe(
        switchMap((e) => {
          if (e instanceof HttpErrorResponse && e.status === 401 && e.error?.codigo === 'NO_AUTENTICADO') {
            session.clear();
            router.navigateByUrl('/login');
          }
          return throwError(() => e);
        }),
      );
    }),
  );
};
