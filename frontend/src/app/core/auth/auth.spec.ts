import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { authInterceptor } from './auth.interceptor';
import { authGuard } from './auth.guard';
import { SessionService } from './session.service';

const KEY = 'cotizador.sesion';

function setup() {
  TestBed.configureTestingModule({
    providers: [
      provideRouter([
        { path: 'login', children: [] },
        { path: 'cotizaciones', canActivate: [authGuard], children: [] },
      ]),
      provideHttpClient(withInterceptors([authInterceptor])),
      provideHttpClientTesting(),
    ],
  });
}

describe('auth', () => {
  beforeEach(() => sessionStorage.clear());

  it('FE: redirectsToLoginOnExpiredSession', () => {
    setup();
    const session = TestBed.inject(SessionService);
    session.start({ token: 't', expiraEn: '2999-01-01T00:00:00-03:00', productor: { nombre: 'A' } });
    const router = TestBed.inject(Router);
    const nav = spyOn(router, 'navigateByUrl').and.resolveTo(true);
    const http = TestBed.inject(HttpTestingController);
    TestBed.inject(HttpClient).get('/api/cotizaciones').subscribe({ error: () => {} });
    const req = http.expectOne('/api/cotizaciones');
    expect(req.request.headers.get('Authorization')).toBe('Bearer t');
    req.flush(
      { codigo: 'NO_AUTENTICADO', mensaje: 'La sesión venció. Ingresá de nuevo', campo: null },
      { status: 401, statusText: 'Unauthorized' },
    );
    expect(nav).toHaveBeenCalledWith('/login');
    expect(session.isLoggedIn()).toBeFalse();
    expect(sessionStorage.getItem(KEY)).toBeNull();
  });

  it('FE: guardRedirectsToLoginWithoutSession', async () => {
    setup();
    const router = TestBed.inject(Router);
    await router.navigateByUrl('/cotizaciones');
    expect(router.url).toBe('/login');
  });

  it('FE: guardAllowsAccessWithSession', async () => {
    setup();
    TestBed.inject(SessionService).start({
      token: 't',
      expiraEn: '2999-01-01T00:00:00-03:00',
      productor: { nombre: 'A' },
    });
    const router = TestBed.inject(Router);
    await router.navigateByUrl('/cotizaciones');
    expect(router.url).toBe('/cotizaciones');
  });

  it('FE: restoresSessionFromSessionStorage', () => {
    sessionStorage.setItem(
      KEY,
      JSON.stringify({ token: 't', expiraEn: '2999-01-01T00:00:00-03:00', productor: { nombre: 'A' } }),
    );
    setup();
    expect(TestBed.inject(SessionService).token()).toBe('t');
  });

  it('FE: discardsExpiredStoredSession', () => {
    sessionStorage.setItem(
      KEY,
      JSON.stringify({ token: 't', expiraEn: '2000-01-01T00:00:00-03:00', productor: { nombre: 'A' } }),
    );
    setup();
    expect(TestBed.inject(SessionService).isLoggedIn()).toBeFalse();
    expect(sessionStorage.getItem(KEY)).toBeNull();
  });
});
