import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Login } from './login';
import { authInterceptor } from '../../core/auth/auth.interceptor';
import { environment } from '../../../environments/environment';

describe('Login', () => {
  const url = `${environment.apiUrl}/api/auth/login`;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
  });

  function fill(el: HTMLElement, email: string, password: string) {
    const e = el.querySelector('input[name="email"]') as HTMLInputElement;
    const p = el.querySelector('input[name="password"]') as HTMLInputElement;
    e.value = email;
    e.dispatchEvent(new Event('input'));
    p.value = password;
    p.dispatchEvent(new Event('input'));
  }

  it('FE: goesToMyQuotesAfterLogin', () => {
    const fixture = TestBed.createComponent(Login);
    const router = TestBed.inject(Router);
    const nav = spyOn(router, 'navigateByUrl').and.resolveTo(true);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    fill(el, 'ana.torres@aseguradora.test', 'Demo2026!');
    (el.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
    const req = http.expectOne(url);
    expect(req.request.body).toEqual({ email: 'ana.torres@aseguradora.test', password: 'Demo2026!' });
    req.flush({
      token: 'tok',
      expiraEn: '2999-01-01T00:00:00-03:00',
      productor: { nombre: 'Ana Torres' },
    });
    expect(nav).toHaveBeenCalledWith('/cotizaciones');
    expect(sessionStorage.length).toBe(1);
  });

  it('FE: showsLoginError', () => {
    const fixture = TestBed.createComponent(Login);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    fill(el, 'ana.torres@aseguradora.test', 'mala');
    (el.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
    http.expectOne(url).flush(
      { codigo: 'LOGIN_INVALIDO', mensaje: 'Usuario o contraseña incorrectos', campo: null },
      { status: 401, statusText: 'Unauthorized' },
    );
    fixture.detectChanges();
    expect(el.querySelector('[role="alert"]')?.textContent).toContain(
      'Usuario o contraseña incorrectos',
    );
  });

  it('FE: loginRequiresEmailAndPassword', () => {
    const fixture = TestBed.createComponent(Login);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    (el.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
    http.expectNone(url);
    fixture.detectChanges();
    expect(el.querySelectorAll('.campo-error').length).toBe(2);
  });
});
