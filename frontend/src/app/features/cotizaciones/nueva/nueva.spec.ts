import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Nueva } from './nueva';
import { Detalle } from '../detalle/detalle';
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

describe('Nueva cotización, Bloque 3 (Plan, suma, cotizar y guardar)', () => {
  const api = `${environment.apiUrl}/api`;
  const cat = `${api}/catalogo`;

  const PLANES = [
    { codigo: 'RC', nombre: 'RC — Responsabilidad civil', descripcion: 'Daños a terceros' },
    { codigo: 'TERCEROS_COMPLETO', nombre: 'Terceros completo', descripcion: 'Terceros más robo e incendio' },
  ];

  /** Matriz de CA-CAT-17. */
  const COBERTURAS = [
    ['RESPONSABILIDAD_CIVIL', 'Responsabilidad civil'],
    ['ROBO_HURTO', 'Robo o hurto, total y parcial'],
    ['INCENDIO', 'Incendio'],
    ['DESTRUCCION_TOTAL', 'Destrucción total'],
    ['GRANIZO', 'Granizo'],
    ['CRISTALES', 'Cristales'],
    ['DANOS_PARCIALES_PROPIO', 'Daños parciales'],
  ];
  const matriz = (incluidas: number) =>
    COBERTURAS.map(([codigo, nombre], i) => ({ codigo, nombre, descripcion: nombre, incluida: i < incluidas }));
  const PLANES_MATRIZ = [
    { codigo: 'RC', nombre: 'RC — Responsabilidad civil', descripcion: 'Daños a terceros', coberturas: matriz(1) },
    { codigo: 'TERCEROS_COMPLETO', nombre: 'Terceros completo', descripcion: 'Terceros más robo e incendio', coberturas: matriz(6) },
    { codigo: 'TODO_RIESGO', nombre: 'Todo riesgo', descripcion: 'Cobertura total', coberturas: matriz(7) },
  ];

  /** Resultado del CA-PRE-14 (B1), con la forma de api.md. */
  const COMPARACION = {
    suma: { asegurada: 10800000, sugerida: 10800000, minima: 8640000, maxima: 12960000 },
    planes: [
      { plan: { codigo: 'RC', nombre: 'RC — Responsabilidad civil' }, primaMensual: 18532.8, impuestos: 3891.89, totalMensual: 22424.69 },
      { plan: { codigo: 'TERCEROS_COMPLETO', nombre: 'Terceros completo' }, primaMensual: 46332.0, impuestos: 9729.72, totalMensual: 56061.72 },
      { plan: { codigo: 'TODO_RIESGO', nombre: 'Todo riesgo' }, primaMensual: 83397.6, impuestos: 17513.5, totalMensual: 100911.1 },
    ],
  };

  const esComparar = (r: { method: string; url: string }) =>
    r.method === 'POST' && r.url === `${api}/cotizaciones/comparar`;

  /** Resultado del CA-PRE-01 (B1), con la forma de api.md. */
  const CALCULO = {
    cliente: {},
    vehiculo: {},
    plan: { codigo: 'TERCEROS_COMPLETO', nombre: 'Terceros completo', tasaMensual: 0.0025 },
    suma: { asegurada: 10800000, sugerida: 10800000, minima: 8640000, maxima: 12960000 },
    desglose: [
      { concepto: 'Base del plan', factor: null, importe: 27000.0 },
      { concepto: 'Factor geográfico', factor: 1.2, importe: 32400.0 },
      { concepto: 'Factor de uso', factor: 1.0, importe: 32400.0 },
      { concepto: 'Factor de antigüedad', factor: 1.1, importe: 35640.0 },
      { concepto: 'Factor de edad', factor: 1.3, importe: 46332.0 },
    ],
    primaMensual: 46332.0,
    porcentajeImpuesto: 0.21,
    impuestos: 9729.72,
    totalMensual: 56061.72,
  };

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'cotizaciones/nueva', component: Nueva },
          { path: 'cotizaciones/:id', component: Detalle },
        ]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
  });

  async function abrir(planes: object[] = PLANES) {
    const harness = await RouterTestingHarness.create('/cotizaciones/nueva');
    const http = TestBed.inject(HttpTestingController);
    http.expectOne(`${cat}/planes`).flush(planes);
    const el = harness.routeNativeElement as HTMLElement;
    const num = el.querySelector('input[name="numero"]') as HTMLInputElement;
    num.value = '30123456';
    num.dispatchEvent(new Event('input'));
    (el.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
    http.expectOne((r) => r.url === `${api}/clientes`).flush({
      id: 1, tipoDocumento: 'DNI', numeroDocumento: '30123456',
      nombre: 'Lucía', apellido: 'Fernández', razonSocial: null,
      fechaNacimiento: '2004-03-15', edad: 22,
      email: 'l@test.com', telefono: '1', domicilio: 'C 1', codigoPostal: '1000',
      localidad: 'CABA', provincia: 'CABA', zona: 'ZONA_1',
    });
    harness.detectChanges();
    return { harness, http, el };
  }

  type Ctx = Awaited<ReturnType<typeof abrir>>;

  function poner(ctx: Ctx, id: string, valor: string) {
    const c = ctx.el.querySelector(`#${id}`) as HTMLSelectElement | HTMLInputElement;
    c.value = valor;
    c.dispatchEvent(new Event(c.tagName === 'SELECT' ? 'change' : 'input'));
    ctx.harness.detectChanges();
  }

  /** Elige AUTO, 2018, Volkswagen, Gol, Base y responde la valuación del CA-FE-10. */
  async function conVersion(planes: object[] = PLANES) {
    const ctx = await abrir(planes);
    const { http } = ctx;
    poner(ctx, 'tipo', 'AUTO');
    http.expectOne((r) => r.url === `${cat}/usos`).flush([{ codigo: 'PARTICULAR', nombre: 'Particular' }]);
    poner(ctx, 'anio', '2018');
    http.expectOne((r) => r.url === `${cat}/marcas`).flush([{ id: 2, nombre: 'Volkswagen' }]);
    ctx.harness.detectChanges();
    poner(ctx, 'marca', '2');
    http.expectOne((r) => r.url === `${cat}/modelos`).flush([{ id: 3, nombre: 'Gol' }]);
    ctx.harness.detectChanges();
    poner(ctx, 'modelo', '3');
    http.expectOne((r) => r.url === `${cat}/versiones`).flush([{ id: 31, nombre: 'Base' }]);
    ctx.harness.detectChanges();
    poner(ctx, 'version', '31');
    http
      .expectOne((r) => r.url === `${api}/valuacion` && r.params.get('versionId') === '31' && r.params.get('anio') === '2018')
      .flush({ valor0km: 18000000, antiguedad: 8, sugerida: 10800000, minima: 8640000, maxima: 12960000 });
    ctx.harness.detectChanges();
    return ctx;
  }

  function elegirPlan(ctx: Ctx, codigo: string) {
    const radios = Array.from(ctx.el.querySelectorAll('input[type="radio"]')) as HTMLInputElement[];
    const nombre = [...PLANES, ...PLANES_MATRIZ].find((p) => p.codigo === codigo)!.nombre;
    radios.find((r) => r.closest('label')?.textContent?.includes(nombre))!.click();
    ctx.harness.detectChanges();
  }

  /** Todo completo y válido, con la patente opcional. */
  async function completo(conPatente = true, planes: object[] = PLANES) {
    const ctx = await conVersion(planes);
    poner(ctx, 'uso', 'PARTICULAR');
    if (conPatente) poner(ctx, 'patente', 'abc123');
    elegirPlan(ctx, 'TERCEROS_COMPLETO');
    return ctx;
  }

  const boton = (ctx: Ctx, id: string) => ctx.el.querySelector(`#${id}`) as HTMLButtonElement | null;
  const texto = (ctx: Ctx) => ctx.el.textContent ?? '';

  async function cotizado(respuesta: object = CALCULO) {
    const ctx = await completo();
    boton(ctx, 'cotizar')!.click();
    ctx.http.expectOne((r) => r.method === 'POST' && r.url === `${api}/cotizaciones/calcular`).flush(respuesta);
    ctx.harness.detectChanges();
    return ctx;
  }

  it('FE: loadsSuggestedSumAndRange_S3', async () => {
    const ctx = await conVersion();
    const rango = ctx.el.querySelector('#rango')?.textContent ?? '';
    expect(rango).toContain('$ 8.640.000');
    expect(rango).toContain('$ 12.960.000');
    expect((ctx.el.querySelector('#suma') as HTMLInputElement).value).toBe('10800000');
    expect(ctx.el.querySelectorAll('input[type="radio"]').length).toBe(2);
    expect(texto(ctx)).toContain('Daños a terceros');
  });

  it('FE: rejectsSumOutsideRange_S5', async () => {
    const ctx = await completo();
    expect(boton(ctx, 'cotizar')!.disabled).toBe(false);
    poner(ctx, 'suma', '8639999');
    expect(texto(ctx)).toContain('La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000');
    expect(boton(ctx, 'cotizar')!.disabled).toBe(true);
  });

  it('FE: quoteButtonNeedsAllFields', async () => {
    const ctx = await completo(false);
    expect(boton(ctx, 'cotizar')!.disabled).toBe(true);
    poner(ctx, 'patente', 'ABC123');
    expect(boton(ctx, 'cotizar')!.disabled).toBe(false);
  });

  it('FE: showsBreakdownAfterQuote', async () => {
    const ctx = await completo();
    boton(ctx, 'cotizar')!.click();
    const req = ctx.http.expectOne((r) => r.method === 'POST' && r.url === `${api}/cotizaciones/calcular`);
    expect(req.request.body).toEqual({
      tipoDocumento: 'DNI', numeroDocumento: '30123456',
      tipoVehiculo: 'AUTO', anioFabricacion: 2018, versionId: 31,
      tipoUso: 'PARTICULAR', patente: 'ABC123',
      plan: 'TERCEROS_COMPLETO', sumaAsegurada: 10800000,
    });
    req.flush(CALCULO);
    ctx.harness.detectChanges();
    const t = texto(ctx);
    for (const s of ['Base del plan', 'Factor geográfico', '1,20', '$ 32.400,00', '$ 46.332,00', '$ 9.729,72', '$ 56.061,72']) {
      expect(t).toContain(s);
    }
    expect(boton(ctx, 'guardar')).not.toBeNull();
  });

  it('FE: changeClearsResult', async () => {
    const ctx = await cotizado();
    expect(ctx.el.querySelector('#resultado')).not.toBeNull();
    elegirPlan(ctx, 'RC');
    expect(ctx.el.querySelector('#resultado')).toBeNull();
    expect(boton(ctx, 'guardar')).toBeNull();
  });

  it('FE: neverComputesPrice', async () => {
    const ctx = await cotizado({
      ...CALCULO,
      desglose: [{ concepto: 'Base del plan', factor: null, importe: 1.0 }],
      primaMensual: 1.0,
      impuestos: 0.21,
      totalMensual: 1.21,
    });
    const t = texto(ctx);
    expect(t).toContain('$ 1,00');
    expect(t).not.toContain('46.332');
    expect(t).not.toContain('56.061');
  });

  it('FE: savesAndGoesToDetail', async () => {
    const ctx = await cotizado();
    boton(ctx, 'guardar')!.click();
    ctx.harness.detectChanges();
    expect(boton(ctx, 'guardar')!.disabled).toBe(true);
    const req = ctx.http.expectOne((r) => r.method === 'POST' && r.url === `${api}/cotizaciones`);
    req.flush({ ...CALCULO, id: 7, numero: 'COT-2026-000001', estado: 'CALCULATED', creadaEn: '2026-11-30T10:00:00-03:00', venceEl: '2026-12-15' }, { status: 201, statusText: 'Created' });
    await ctx.harness.fixture.whenStable();
    expect(TestBed.inject(Router).url).toBe('/cotizaciones/7');
    ctx.http.expectOne(`${api}/cotizaciones/7`).flush({ ...CALCULO, id: 7, numero: 'COT-2026-000001', estado: 'CALCULATED', creadaEn: '2026-11-30T10:00:00-03:00', venceEl: '2026-12-15', poliza: null });
    ctx.harness.detectChanges();
    expect(ctx.harness.routeNativeElement?.textContent).toContain('Cotización COT-2026-000001 guardada');
  });

  it('FE: showsQuoteErrorAsReceived', async () => {
    const ctx = await completo();
    boton(ctx, 'cotizar')!.click();
    ctx.http.expectOne((r) => r.url === `${api}/cotizaciones/calcular`).flush(
      { codigo: 'SUMA_FUERA_DE_RANGO', mensaje: 'Mensaje de la API', campo: 'sumaAsegurada' },
      { status: 422, statusText: 'Unprocessable Entity' },
    );
    ctx.harness.detectChanges();
    expect(ctx.el.querySelector('#error-cotizar')?.textContent).toContain('Mensaje de la API');
    expect(boton(ctx, 'guardar')).toBeNull();
  });

  it('FE: showsPlanComparisonTable_P4', async () => {
    const ctx = await abrir(PLANES_MATRIZ);
    const cols = Array.from(ctx.el.querySelectorAll('thead th[scope="col"]:not(.sr-only)')).map((c) => c.textContent ?? '');
    expect(cols.length).toBe(3);
    expect(cols[0]).toContain('RC');
    expect(cols[1]).toContain('Terceros completo');
    expect(cols[2]).toContain('Todo riesgo');
    const filas = Array.from(ctx.el.querySelectorAll('tbody tr.cobertura'));
    expect(filas.length).toBe(7);
    const incluidas = [1, 6, 7];
    filas.forEach((fila, i) => {
      const marcas = Array.from(fila.querySelectorAll('td')).map((td) => td.textContent?.trim());
      expect(marcas).toEqual(incluidas.map((n) => (i < n ? '✓' : '✗')));
    });
    expect(ctx.el.querySelector('tr.precios')).toBeNull();
  });

  it('FE: showsPricePerPlan_P6', async () => {
    const ctx = await completo(true, PLANES_MATRIZ);
    const req = ctx.http.expectOne(esComparar);
    expect(req.request.body).toEqual({
      tipoDocumento: 'DNI', numeroDocumento: '30123456',
      tipoVehiculo: 'AUTO', anioFabricacion: 2018, versionId: 31,
      tipoUso: 'PARTICULAR', patente: 'ABC123', sumaAsegurada: 10800000,
    });
    req.flush(COMPARACION);
    ctx.harness.detectChanges();
    const precios = Array.from(ctx.el.querySelectorAll('tr.precios td')).map((td) => td.textContent?.trim());
    expect(precios).toEqual(['$ 22.424,69', '$ 56.061,72', '$ 100.911,10']);
    const celdas = (sel: string) =>
      Array.from(ctx.el.querySelectorAll(`${sel} td`)).map((td) => td.textContent?.trim());
    expect(celdas('tr.prima')).toEqual(['$ 18.532,80', '$ 46.332,00', '$ 83.397,60']);
    expect(celdas('tr.impuestos')).toEqual(['$ 3.891,89', '$ 9.729,72', '$ 17.513,50']);
    expect(ctx.el.querySelector('tr.prima th')?.textContent).toContain('Prima mensual');
    expect(ctx.el.querySelector('tr.impuestos th')?.textContent).toContain('Impuestos');
  });

  it('FE: noPricesUntilComplete_P6', async () => {
    const ctx = await completo(false, PLANES_MATRIZ);
    ctx.http.expectNone(esComparar);
    expect(ctx.el.querySelectorAll('tbody tr.cobertura').length).toBe(7);
    expect(ctx.el.querySelector('tr.precios')).toBeNull();
  });

  it('FE: repricesWhenSumChanges_P6', async () => {
    const ctx = await completo(true, PLANES_MATRIZ);
    ctx.http.expectOne(esComparar).flush(COMPARACION);
    ctx.harness.detectChanges();
    poner(ctx, 'suma', '9000000');
    expect(ctx.el.querySelector('tr.precios')).toBeNull();
    const req = ctx.http.expectOne(esComparar);
    expect((req.request.body as { sumaAsegurada: number }).sumaAsegurada).toBe(9000000);
    req.flush({
      suma: { ...COMPARACION.suma, asegurada: 9000000 },
      planes: COMPARACION.planes.map((p) => ({ ...p, totalMensual: 1000.5 })),
    });
    ctx.harness.detectChanges();
    const precios = Array.from(ctx.el.querySelectorAll('tr.precios td')).map((td) => td.textContent?.trim());
    expect(precios).toEqual(['$ 1.000,50', '$ 1.000,50', '$ 1.000,50']);
  });

  it('FE: selectsSinglePlan_P1', async () => {
    const ctx = await completo(true, PLANES_MATRIZ);
    ctx.http.expectOne(esComparar).flush(COMPARACION);
    ctx.harness.detectChanges();
    elegirPlan(ctx, 'TODO_RIESGO');
    ctx.http.expectNone(esComparar);
    const radios = Array.from(ctx.el.querySelectorAll('input[type="radio"]')) as HTMLInputElement[];
    expect(radios.length).toBe(3);
    expect(radios.filter((r) => r.checked).length).toBe(1);
    expect(radios[2].checked).toBe(true);
    boton(ctx, 'cotizar')!.click();
    const req = ctx.http.expectOne((r) => r.method === 'POST' && r.url === `${api}/cotizaciones/calcular`);
    expect((req.request.body as { plan: string }).plan).toBe('TODO_RIESGO');
  });

  it('FE: showsNoServerMessageOnQuote', async () => {
    const ctx = await completo();
    boton(ctx, 'cotizar')!.click();
    ctx.http.expectOne((r) => r.url === `${api}/cotizaciones/calcular`).error(new ProgressEvent('error'));
    ctx.harness.detectChanges();
    expect(ctx.el.querySelector('#error-cotizar')?.textContent).toContain(
      'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.',
    );
  });
});
