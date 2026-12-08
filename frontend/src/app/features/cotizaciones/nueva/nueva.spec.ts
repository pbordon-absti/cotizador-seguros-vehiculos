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

describe('Nueva cotización, Bloque 2 (Vehículo)', () => {
  const cat = `${environment.apiUrl}/api/catalogo`;
  const clienteBase = `${environment.apiUrl}/api/clientes`;

  beforeEach(() => {
    sessionStorage.clear();
    jasmine.clock().install();
    jasmine.clock().mockDate(new Date(2026, 5, 1));
    TestBed.configureTestingModule({
      imports: [Nueva],
      providers: [provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()],
    });
  });

  afterEach(() => jasmine.clock().uninstall());

  function conCliente() {
    const fixture = TestBed.createComponent(Nueva);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const num = el.querySelector('input[name="numero"]') as HTMLInputElement;
    num.value = '30123456';
    num.dispatchEvent(new Event('input'));
    (el.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
    http.expectOne((r) => r.url === clienteBase).flush({
      id: 1, tipoDocumento: 'DNI', numeroDocumento: '30123456',
      nombre: 'Lucía', apellido: 'Fernández', razonSocial: null,
      fechaNacimiento: '2004-03-15', edad: 22,
      email: 'l@test.com', telefono: '1', domicilio: 'C 1', codigoPostal: '1000',
      localidad: 'CABA', provincia: 'CABA', zona: 'ZONA_1',
    });
    fixture.detectChanges();
    return { fixture, http, el };
  }

  const campo = (el: HTMLElement, id: string) =>
    el.querySelector(`#bloque-vehiculo #${id}`) as HTMLSelectElement | HTMLInputElement;

  function poner(fixture: { detectChanges(): void }, el: HTMLElement, id: string, valor: string) {
    const c = campo(el, id);
    c.value = valor;
    c.dispatchEvent(new Event(c.tagName === 'SELECT' ? 'change' : 'input'));
    fixture.detectChanges();
  }

  const USOS = [
    { codigo: 'PARTICULAR', nombre: 'Particular' },
    { codigo: 'TAXI_REMIS', nombre: 'Taxi / Remis' },
  ];

  /** Carga AUTO, 2018, Volkswagen, Gol, Base, TAXI_REMIS y ABC123. */
  function cargaCompleta() {
    const ctx = conCliente();
    const { fixture, http, el } = ctx;
    poner(fixture, el, 'tipo', 'AUTO');
    http.expectOne((r) => r.url === `${cat}/usos` && r.params.get('tipo') === 'AUTO').flush(USOS);
    poner(fixture, el, 'anio', '2018');
    http.expectOne((r) => r.url === `${cat}/marcas` && r.params.get('anio') === '2018')
      .flush([{ id: 2, nombre: 'Volkswagen' }]);
    fixture.detectChanges();
    poner(fixture, el, 'marca', '2');
    http.expectOne((r) => r.url === `${cat}/modelos` && r.params.get('marcaId') === '2')
      .flush([{ id: 3, nombre: 'Gol' }]);
    fixture.detectChanges();
    poner(fixture, el, 'modelo', '3');
    http.expectOne((r) => r.url === `${cat}/versiones` && r.params.get('modeloId') === '3')
      .flush([{ id: 31, nombre: 'Base' }]);
    fixture.detectChanges();
    poner(fixture, el, 'version', '31');
    poner(fixture, el, 'uso', 'TAXI_REMIS');
    poner(fixture, el, 'patente', 'abc123');
    return ctx;
  }

  it('FE: yearListFrom2010ToCurrent_V3', () => {
    const { el } = conCliente();
    const anios = Array.from(campo(el, 'anio').querySelectorAll('option'))
      .map((o) => o.value)
      .filter((v) => v !== '');
    expect(anios.length).toBe(17);
    expect(anios[0]).toBe('2010');
    expect(anios).toContain('2026');
    expect(anios).not.toContain('2009');
    expect(anios).not.toContain('2027');
  });

  it('FE: changingYearClearsDependents_V4', () => {
    const { fixture, http, el } = cargaCompleta();
    expect(campo(el, 'marca').value).toBe('2');
    poner(fixture, el, 'anio', '2017');
    http.expectOne((r) => r.url === `${cat}/marcas` && r.params.get('anio') === '2017').flush([]);
    fixture.detectChanges();
    expect(campo(el, 'marca').value).toBe('');
    expect(campo(el, 'modelo').value).toBe('');
    expect(campo(el, 'version').value).toBe('');
    expect(campo(el, 'tipo').value).toBe('AUTO');
    expect(campo(el, 'uso').value).toBe('TAXI_REMIS');
    expect(campo(el, 'patente').value).toBe('ABC123');
  });

  it('FE: changingTypeClearsDependents_V5', () => {
    const { fixture, http, el } = cargaCompleta();
    poner(fixture, el, 'tipo', 'MOTO');
    http.expectOne((r) => r.url === `${cat}/usos` && r.params.get('tipo') === 'MOTO')
      .flush([{ codigo: 'PARTICULAR', nombre: 'Particular' }]);
    http.expectOne((r) => r.url === `${cat}/marcas` && r.params.get('tipo') === 'MOTO').flush([]);
    fixture.detectChanges();
    expect(campo(el, 'marca').value).toBe('');
    expect(campo(el, 'modelo').value).toBe('');
    expect(campo(el, 'version').value).toBe('');
    expect(campo(el, 'uso').value).toBe('');
    expect(campo(el, 'anio').value).toBe('2018');
    expect(campo(el, 'patente').value).toBe('ABC123');
  });

  it('FE: usesFilteredByType_V5', () => {
    const { fixture, http, el } = conCliente();
    poner(fixture, el, 'tipo', 'CAMION');
    http.expectOne((r) => r.url === `${cat}/usos` && r.params.get('tipo') === 'CAMION').flush([
      { codigo: 'PARTICULAR', nombre: 'Particular' },
      { codigo: 'COMERCIAL', nombre: 'Comercial' },
      { codigo: 'TRANSPORTE_CARGA', nombre: 'Transporte de carga' },
      { codigo: 'TRANSPORTE_PASAJEROS', nombre: 'Transporte de pasajeros' },
      { codigo: 'AGRICOLA', nombre: 'Agrícola' },
    ]);
    fixture.detectChanges();
    const textos = Array.from(campo(el, 'uso').querySelectorAll('option'))
      .filter((o) => o.value !== '')
      .map((o) => o.textContent?.trim());
    expect(textos).toEqual([
      'Particular', 'Comercial', 'Transporte de carga', 'Transporte de pasajeros', 'Agrícola',
    ]);
  });
});
