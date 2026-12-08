import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Nueva } from './nueva';
import { authInterceptor } from '../../../core/auth/auth.interceptor';
import { environment } from '../../../../environments/environment';

describe('Nueva cotización, Bloque 1 (Cliente)', () => {
  const base = `${environment.apiUrl}/api/clientes`;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Nueva],
      providers: [provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()],
    });
  });

  function buscar(el: HTMLElement, tipo: string, numero: string) {
    const sel = el.querySelector('select[name="tipoDocumento"]') as HTMLSelectElement;
    sel.value = tipo;
    sel.dispatchEvent(new Event('change'));
    const num = el.querySelector('input[name="numero"]') as HTMLInputElement;
    num.value = numero;
    num.dispatchEvent(new Event('input'));
    (el.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
  }

  const bloqueDeshabilitado = (el: HTMLElement, id: string) =>
    (el.querySelector(`#${id}`) as HTMLFieldSetElement).disabled;

  it('FE: blocksNextBlocksWhenClientNotFound_C1', () => {
    const fixture = TestBed.createComponent(Nueva);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    buscar(el, 'DNI', '99999999');
    const req = http.expectOne(
      (r) => r.url === base && r.params.get('tipoDocumento') === 'DNI' && r.params.get('numero') === '99999999',
    );
    req.flush(
      { codigo: 'CLIENTE_NO_ENCONTRADO', mensaje: 'Cliente no encontrado', campo: null },
      { status: 404, statusText: 'Not Found' },
    );
    fixture.detectChanges();
    expect(el.querySelector('[role="alert"]')?.textContent).toContain('Cliente no encontrado');
    expect(bloqueDeshabilitado(el, 'bloque-vehiculo')).toBe(true);
    expect(bloqueDeshabilitado(el, 'bloque-plan')).toBe(true);
  });

  it('FE: showsClientReadOnly_C6', () => {
    const fixture = TestBed.createComponent(Nueva);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    buscar(el, 'DNI', '30123456');
    http.expectOne((r) => r.url === base && r.params.get('numero') === '30123456').flush({
      id: 1, tipoDocumento: 'DNI', numeroDocumento: '30123456',
      nombre: 'Lucía', apellido: 'Fernández', razonSocial: null,
      fechaNacimiento: '2004-03-15', edad: 22,
      email: 'lucia@test.com', telefono: '1111', domicilio: 'Calle 1', codigoPostal: '1000',
      localidad: 'CABA', provincia: 'CABA', zona: 'ZONA_1',
    });
    fixture.detectChanges();
    const datos = el.querySelector('#datos-cliente') as HTMLElement;
    const texto = datos.textContent ?? '';
    for (const t of ['Lucía', 'Fernández', '15/03/2004', '22', 'CABA']) {
      expect(texto).toContain(t);
    }
    expect(datos.querySelectorAll('input, select, textarea').length).toBe(0);
    expect(bloqueDeshabilitado(el, 'bloque-vehiculo')).toBe(false);
    expect(bloqueDeshabilitado(el, 'bloque-plan')).toBe(false);
  });

  it('FE: showsCompanyWithoutBirthDate_C2', () => {
    const fixture = TestBed.createComponent(Nueva);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    buscar(el, 'CUIT', '30-71234567-1');
    http.expectOne((r) => r.url === base && r.params.get('tipoDocumento') === 'CUIT').flush({
      id: 2, tipoDocumento: 'CUIT', numeroDocumento: '30712345671',
      nombre: null, apellido: null, razonSocial: 'Transportes del Litoral S.A.',
      fechaNacimiento: null, edad: null,
      email: 'e@test.com', telefono: '2222', domicilio: 'Av 2', codigoPostal: '3000',
      localidad: 'Santa Fe', provincia: 'Santa Fe', zona: 'ZONA_2',
    });
    fixture.detectChanges();
    const texto = (el.querySelector('#datos-cliente') as HTMLElement).textContent ?? '';
    expect(texto).toContain('Transportes del Litoral S.A.');
    expect(texto).not.toContain('Nacimiento');
    expect(texto).not.toContain('Edad');
  });

  it('FE: showsInvalidDocumentMessageAsReceived', () => {
    const fixture = TestBed.createComponent(Nueva);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    buscar(el, 'DNI', '123456');
    http.expectOne((r) => r.url === base && r.params.get('numero') === '123456').flush(
      { codigo: 'DOCUMENTO_INVALIDO', mensaje: 'El número de documento no es válido', campo: 'numero' },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();
    expect(el.querySelector('[role="alert"]')?.textContent).toContain('El número de documento no es válido');
    expect(bloqueDeshabilitado(el, 'bloque-vehiculo')).toBe(true);
    expect(bloqueDeshabilitado(el, 'bloque-plan')).toBe(true);
  });
});
