import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { App } from './app';
import { authGuard } from './core/auth/auth.guard';
import { authInterceptor } from './core/auth/auth.interceptor';
import { SessionService } from './core/auth/session.service';

const KEY = 'cotizador.sesion';
const SESION = { token: 't', expiraEn: '2999-01-01T00:00:00-03:00', productor: { nombre: 'Ana' } };

function setup() {
  TestBed.configureTestingModule({
    imports: [App],
    providers: [
      provideHttpClient(withInterceptors([authInterceptor])),
      provideHttpClientTesting(),
      provideRouter([
        { path: 'login', children: [] },
        { path: 'cotizaciones', canActivate: [authGuard], children: [] },
      ]),
    ],
  });
  const fixture = TestBed.createComponent(App);
  fixture.detectChanges();
  return fixture;
}

function boton(fixture: { nativeElement: unknown }): HTMLButtonElement | null {
  return (fixture.nativeElement as HTMLElement).querySelector('button.cerrar-sesion');
}

describe('App', () => {
  beforeEach(() => sessionStorage.clear());

  it('renders the app title_E1_4', () => {
    const fixture = setup();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(fixture.componentInstance).toBeTruthy();
    expect(compiled.querySelector('h1')?.textContent).toContain('Cotizador de seguros');
  });

  it('FE: showsLogoutButtonOnlyWithSession_UX8', async () => {
    const fixture = setup();
    expect(boton(fixture)).toBeNull();

    TestBed.inject(SessionService).start(SESION);
    fixture.detectChanges();
    await fixture.whenStable();
    expect(boton(fixture)?.textContent).toContain('Cerrar sesión');
  });

  it('FE: logoutCallsApiClearsSessionAndGoesToLogin_UX8', async () => {
    const fixture = setup();
    const session = TestBed.inject(SessionService);
    session.start(SESION);
    fixture.detectChanges();
    const router = TestBed.inject(Router);
    const nav = spyOn(router, 'navigateByUrl').and.resolveTo(true);
    const http = TestBed.inject(HttpTestingController);

    boton(fixture)!.click();
    const req = http.expectOne('http://localhost:8080/api/auth/logout');
    expect(req.request.method).toBe('POST');
    expect(req.request.headers.get('Authorization')).toBe('Bearer t');
    expect(session.isLoggedIn()).toBeTrue(); // todavía no respondió el servidor
    req.flush(null, { status: 204, statusText: 'No Content' });

    expect(sessionStorage.getItem(KEY)).toBeNull();
    expect(session.isLoggedIn()).toBeFalse();
    expect(nav).toHaveBeenCalledWith('/login');
  });

  it('FE: logoutClearsSessionEvenIfServerFails_UX8', async () => {
    const fixture = setup();
    const session = TestBed.inject(SessionService);
    session.start(SESION);
    fixture.detectChanges();
    const router = TestBed.inject(Router);
    const nav = spyOn(router, 'navigateByUrl').and.resolveTo(true);
    const http = TestBed.inject(HttpTestingController);

    boton(fixture)!.click();
    http.expectOne('http://localhost:8080/api/auth/logout').error(new ProgressEvent('error'), { status: 0 });

    expect(sessionStorage.getItem(KEY)).toBeNull();
    expect(session.isLoggedIn()).toBeFalse();
    expect(nav).toHaveBeenCalledWith('/login');
  });

  it('FE: redirectsToLoginAfterLogout_UX8', async () => {
    const fixture = setup();
    TestBed.inject(SessionService).start(SESION);
    fixture.detectChanges();
    const router = TestBed.inject(Router);
    const http = TestBed.inject(HttpTestingController);

    boton(fixture)!.click();
    http.expectOne('http://localhost:8080/api/auth/logout').flush(null, { status: 204, statusText: 'No Content' });
    await fixture.whenStable();
    await router.navigateByUrl('/cotizaciones');

    expect(router.url).toBe('/login');
  });
});
