import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Nueva } from './nueva';
import { Detalle } from '../detalle/detalle';
import { authInterceptor } from '../../../core/auth/auth.interceptor';
import { environment } from '../../../../environments/environment';
import { elegirOpcion, estaDeshabilitado, seleccion, textosDeOpciones } from '../../../testing/dropdown';

describe('Nueva cotización, Bloque 1 (Cliente)', () => {
  const base = `${environment.apiUrl}/api/clientes`;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Nueva],
      providers: [provideRouter([]), provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()],
    });
  });

  function buscar(fixture: { detectChanges(): void }, el: HTMLElement, tipo: string, numero: string) {
    elegirOpcion(fixture, el.querySelector('#tipoDocumento') as HTMLElement, tipo);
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
    buscar(fixture, el, 'DNI', '99999999');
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
    buscar(fixture, el, 'DNI', '30123456');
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
    expect(datos.querySelectorAll('input, select, textarea, nx-dropdown').length).toBe(0);
    expect(bloqueDeshabilitado(el, 'bloque-vehiculo')).toBe(false);
    // CA-FE-41: el bloque 3 sigue deshabilitado hasta tener el vehículo completo.
    expect(bloqueDeshabilitado(el, 'bloque-plan')).toBe(true);
  });

  it('FE: showsCompanyWithoutBirthDate_C2', () => {
    const fixture = TestBed.createComponent(Nueva);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    buscar(fixture, el, 'CUIT', '30-71234567-1');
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
    buscar(fixture, el, 'DNI', '123456');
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
      providers: [provideRouter([]), provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()],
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
    el.querySelector(`#bloque-vehiculo #${id}`) as HTMLElement;
  const valorDe = (el: HTMLElement, id: string) =>
    id === 'patente' ? (campo(el, id) as HTMLInputElement).value : seleccion(campo(el, id));
  const deshabilitado = (el: HTMLElement, id: string) =>
    id === 'patente' ? (campo(el, id) as HTMLInputElement).disabled : estaDeshabilitado(campo(el, id));

  /** Las listas se eligen por el texto visible de la opción; la patente se escribe. */
  function poner(fixture: { detectChanges(): void }, el: HTMLElement, id: string, texto: string) {
    const c = campo(el, id);
    if (id === 'patente') {
      (c as HTMLInputElement).value = texto;
      c.dispatchEvent(new Event('input'));
      fixture.detectChanges();
    } else {
      elegirOpcion(fixture, c, texto);
    }
  }

  const USOS = [
    { codigo: 'PARTICULAR', nombre: 'Particular' },
    { codigo: 'TAXI_REMIS', nombre: 'Taxi / Remis' },
  ];

  /** Carga AUTO, 2018, Volkswagen, Gol, Base, TAXI_REMIS y ABC123. */
  function cargaCompleta() {
    const ctx = conCliente();
    const { fixture, http, el } = ctx;
    poner(fixture, el, 'tipo', 'Auto');
    http.expectOne((r) => r.url === `${cat}/usos` && r.params.get('tipo') === 'AUTO').flush(USOS);
    poner(fixture, el, 'anio', '2018');
    http.expectOne((r) => r.url === `${cat}/marcas` && r.params.get('anio') === '2018')
      .flush([{ id: 2, nombre: 'Volkswagen' }]);
    fixture.detectChanges();
    poner(fixture, el, 'marca', 'Volkswagen');
    http.expectOne((r) => r.url === `${cat}/modelos` && r.params.get('marcaId') === '2')
      .flush([{ id: 3, nombre: 'Gol' }]);
    fixture.detectChanges();
    poner(fixture, el, 'modelo', 'Gol');
    http.expectOne((r) => r.url === `${cat}/versiones` && r.params.get('modeloId') === '3')
      .flush([{ id: 31, nombre: 'Base' }]);
    fixture.detectChanges();
    poner(fixture, el, 'version', 'Base');
    poner(fixture, el, 'uso', 'Taxi / Remis');
    poner(fixture, el, 'patente', 'abc123');
    return ctx;
  }

  it('FE: yearListFrom2010ToCurrent_V3', () => {
    const { fixture, el } = conCliente();
    poner(fixture, el, 'tipo', 'Auto'); // CA-FE-40: el año se habilita con el tipo elegido
    const anios = textosDeOpciones(fixture, campo(el, 'anio'));
    expect(anios.length).toBe(17);
    expect(anios[0]).toBe('2010');
    expect(anios).toContain('2026');
    expect(anios).not.toContain('2009');
    expect(anios).not.toContain('2027');
  });

  it('FE: changingYearClearsDependents_V4', async () => {
    const { fixture, http, el } = cargaCompleta();
    expect(valorDe(el, 'marca')).toBe('Volkswagen');
    poner(fixture, el, 'anio', '2017');
    http.expectOne((r) => r.url === `${cat}/marcas` && r.params.get('anio') === '2017').flush([]);
    await fixture.whenStable();
    fixture.detectChanges();
    expect(valorDe(el, 'marca')).toBe('');
    expect(valorDe(el, 'modelo')).toBe('');
    expect(valorDe(el, 'version')).toBe('');
    expect(valorDe(el, 'tipo')).toBe('Auto');
    expect(valorDe(el, 'uso')).toBe('Taxi / Remis');
    expect(valorDe(el, 'patente')).toBe('ABC123');
  });

  it('FE: changingTypeClearsDependents_V5', async () => {
    const { fixture, http, el } = cargaCompleta();
    poner(fixture, el, 'tipo', 'Moto');
    http.expectOne((r) => r.url === `${cat}/usos` && r.params.get('tipo') === 'MOTO')
      .flush([{ codigo: 'PARTICULAR', nombre: 'Particular' }]);
    http.expectOne((r) => r.url === `${cat}/marcas` && r.params.get('tipo') === 'MOTO').flush([]);
    await fixture.whenStable();
    fixture.detectChanges();
    expect(valorDe(el, 'marca')).toBe('');
    expect(valorDe(el, 'modelo')).toBe('');
    expect(valorDe(el, 'version')).toBe('');
    expect(valorDe(el, 'uso')).toBe('');
    expect(valorDe(el, 'anio')).toBe('2018');
    expect(valorDe(el, 'patente')).toBe('ABC123');
  });

  // CA-FE-40
  it('FE: enablesVehicleFieldsInOrder (CA-FE-40)', async () => {
    const { fixture, http, el } = conCliente();
    const orden = ['tipo', 'anio', 'marca', 'modelo', 'version', 'uso', 'patente'];
    const deshabilitados = () => orden.map((id) => deshabilitado(el, id));
    expect(deshabilitados()).toEqual([false, true, true, true, true, true, true]);
    poner(fixture, el, 'tipo', 'Auto');
    http.expectOne((r) => r.url === `${cat}/usos`).flush(USOS);
    fixture.detectChanges();
    expect(deshabilitados()).toEqual([false, false, true, true, true, true, true]);
    poner(fixture, el, 'anio', '2018');
    http.expectOne((r) => r.url === `${cat}/marcas`).flush([{ id: 2, nombre: 'Volkswagen' }]);
    fixture.detectChanges();
    expect(deshabilitados()).toEqual([false, false, false, true, true, true, true]);
    poner(fixture, el, 'marca', 'Volkswagen');
    http.expectOne((r) => r.url === `${cat}/modelos`).flush([{ id: 3, nombre: 'Gol' }]);
    fixture.detectChanges();
    expect(deshabilitados()).toEqual([false, false, false, false, true, true, true]);
    poner(fixture, el, 'modelo', 'Gol');
    http.expectOne((r) => r.url === `${cat}/versiones`).flush([{ id: 31, nombre: 'Base' }]);
    fixture.detectChanges();
    expect(deshabilitados()).toEqual([false, false, false, false, false, true, true]);
    poner(fixture, el, 'version', 'Base');
    expect(deshabilitados()).toEqual([false, false, false, false, false, false, true]);
    poner(fixture, el, 'uso', 'Particular');
    expect(deshabilitados()).toEqual([false, false, false, false, false, false, false]);
    // Al cambiar un campo anterior, los siguientes se vacían y vuelven a deshabilitarse.
    poner(fixture, el, 'anio', '2017');
    http.expectOne((r) => r.url === `${cat}/marcas` && r.params.get('anio') === '2017').flush([]);
    fixture.detectChanges();
    expect(deshabilitados().slice(0, 3)).toEqual([false, false, false]);
    expect(deshabilitados().slice(3)).toEqual([true, true, true, true]);
    await fixture.whenStable();
    fixture.detectChanges();
    expect(valorDe(el, 'marca')).toBe('');
    expect(valorDe(el, 'modelo')).toBe('');
    expect(valorDe(el, 'version')).toBe('');
  });

  it('FE: usesFilteredByType_V5', () => {
    const { fixture, http, el } = conCliente();
    poner(fixture, el, 'tipo', 'Camión');
    http.expectOne((r) => r.url === `${cat}/usos` && r.params.get('tipo') === 'CAMION').flush([
      { codigo: 'PARTICULAR', nombre: 'Particular' },
      { codigo: 'COMERCIAL', nombre: 'Comercial' },
      { codigo: 'TRANSPORTE_CARGA', nombre: 'Transporte de carga' },
      { codigo: 'TRANSPORTE_PASAJEROS', nombre: 'Transporte de pasajeros' },
      { codigo: 'AGRICOLA', nombre: 'Agrícola' },
    ]);
    // CA-FE-40: la lista de usos se abre recién con la versión elegida.
    poner(fixture, el, 'anio', '2018');
    http.expectOne((r) => r.url === `${cat}/marcas`).flush([{ id: 2, nombre: 'Scania' }]);
    fixture.detectChanges();
    poner(fixture, el, 'marca', 'Scania');
    http.expectOne((r) => r.url === `${cat}/modelos`).flush([{ id: 3, nombre: 'R450' }]);
    fixture.detectChanges();
    poner(fixture, el, 'modelo', 'R450');
    http.expectOne((r) => r.url === `${cat}/versiones`).flush([{ id: 31, nombre: 'Base' }]);
    fixture.detectChanges();
    poner(fixture, el, 'version', 'Base');
    http.match((r) => r.url === `${environment.apiUrl}/api/valuacion`);
    const textos = textosDeOpciones(fixture, campo(el, 'uso'));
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

  /** Las listas se eligen por el texto visible de la opción; el resto de los campos se escribe. */
  function poner(ctx: Ctx, id: string, valor: string) {
    const c = ctx.el.querySelector(`#${id}`) as HTMLElement;
    if (c.tagName === 'NX-DROPDOWN') {
      elegirOpcion(ctx.harness, c, valor);
      return;
    }
    (c as HTMLInputElement).value = valor;
    c.dispatchEvent(new Event('input'));
    ctx.harness.detectChanges();
  }

  /** Elige Auto, 2018, Volkswagen, Gol, Base y responde la valuación del CA-FE-10. */
  async function conVersion(planes: object[] = PLANES) {
    const ctx = await abrir(planes);
    const { http } = ctx;
    poner(ctx, 'tipo', 'Auto');
    http.expectOne((r) => r.url === `${cat}/usos`).flush([{ codigo: 'PARTICULAR', nombre: 'Particular' }]);
    poner(ctx, 'anio', '2018');
    http.expectOne((r) => r.url === `${cat}/marcas`).flush([{ id: 2, nombre: 'Volkswagen' }]);
    ctx.harness.detectChanges();
    poner(ctx, 'marca', 'Volkswagen');
    http.expectOne((r) => r.url === `${cat}/modelos`).flush([{ id: 3, nombre: 'Gol' }]);
    ctx.harness.detectChanges();
    poner(ctx, 'modelo', 'Gol');
    http.expectOne((r) => r.url === `${cat}/versiones`).flush([{ id: 31, nombre: 'Base' }]);
    ctx.harness.detectChanges();
    poner(ctx, 'version', 'Base');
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

  /** Cliente, vehículo y suma completos y válidos, sin pulsar Cotizar ni elegir plan. */
  async function completo(conPatente = true, planes: object[] = PLANES_MATRIZ) {
    const ctx = await conVersion(planes);
    poner(ctx, 'uso', 'Particular');
    if (conPatente) poner(ctx, 'patente', 'abc123');
    return ctx;
  }

  const boton = (ctx: Ctx, id: string) => ctx.el.querySelector(`#${id}`) as HTMLButtonElement | null;
  const texto = (ctx: Ctx) => ctx.el.textContent ?? '';
  const radios = (ctx: Ctx) => Array.from(ctx.el.querySelectorAll('label.plan input[type="radio"]')) as HTMLInputElement[];
  const esCalcular = (r: { method: string; url: string }) =>
    r.method === 'POST' && r.url === `${api}/cotizaciones/calcular`;
  const celdas = (ctx: Ctx, sel: string) =>
    Array.from(ctx.el.querySelectorAll(`${sel} td`)).map((td) => td.textContent?.trim());

  /** Pulsa Cotizar y responde comparar: recién ahí aparecen los precios. */
  function cotizarPrecios(ctx: Ctx, respuesta: object = COMPARACION) {
    boton(ctx, 'cotizar')!.click();
    ctx.http.expectOne(esComparar).flush(respuesta);
    ctx.harness.detectChanges();
  }

  async function conPrecios() {
    const ctx = await completo();
    cotizarPrecios(ctx);
    return ctx;
  }

  /** Con precios, elige Terceros completo y responde calcular. */
  async function cotizado(respuesta: object = CALCULO) {
    const ctx = await conPrecios();
    elegirPlan(ctx, 'TERCEROS_COMPLETO');
    ctx.http.expectOne(esCalcular).flush(respuesta);
    ctx.harness.detectChanges();
    return ctx;
  }

  it('FE: loadsSuggestedSumAndRange_S3', async () => {
    const ctx = await conVersion();
    const rango = ctx.el.querySelector('#rango')?.textContent ?? '';
    expect(rango).toContain('$ 8.640.000');
    expect(rango).toContain('$ 12.960.000');
    expect((ctx.el.querySelector('#suma') as HTMLInputElement).value).toBe('$ 10.800.000'); // CA-FE-37
    expect(ctx.el.querySelectorAll('input[type="radio"]').length).toBe(2);
    expect(texto(ctx)).toContain('Daños a terceros');
  });

  // CA-FE-37
  it('FE: formatsSumWithThousandsAndSendsNumber (CA-FE-37)', async () => {
    const ctx = await completo();
    const suma = ctx.el.querySelector('#suma') as HTMLInputElement;
    expect(suma.type).toBe('text');
    expect(suma.getAttribute('inputmode')).toBe('numeric');
    expect(suma.value).toBe('$ 10.800.000');
    poner(ctx, 'suma', '9500000');
    expect(suma.value).toBe('$ 9.500.000');
    ctx.http.expectNone(esComparar); // cambiar la suma no pide nada solo (CA-FE-32)
    boton(ctx, 'cotizar')!.click();
    const req = ctx.http.expectOne(esComparar);
    expect((req.request.body as { sumaAsegurada: number }).sumaAsegurada).toBe(9500000);
    req.flush(COMPARACION);
    // Solo dígitos: se descarta el resto y se reformatea.
    poner(ctx, 'suma', 'abc 12.3x4');
    expect(suma.value).toBe('$ 1.234');
    // Vacío: sin valor, Cotizar deshabilitado.
    poner(ctx, 'suma', '');
    expect(suma.value).toBe('');
    expect(boton(ctx, 'cotizar')!.disabled).toBe(true);
    // El rango se valida sobre el número (CA-FE-11), con el mismo mensaje.
    poner(ctx, 'suma', '8639999');
    expect(texto(ctx)).toContain('La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000');
  });

  // CA-FE-41
  it('FE: plansBlockLockedUntilVehicleComplete (CA-FE-41)', async () => {
    const ctx = await conVersion(PLANES_MATRIZ);
    const bloque = () => ctx.el.querySelector('#bloque-plan') as HTMLFieldSetElement;
    const suma = () => ctx.el.querySelector('#suma') as HTMLInputElement;
    const soloCoberturas = () => {
      expect(ctx.el.querySelectorAll('tbody tr.cobertura').length).toBe(7);
      expect(ctx.el.querySelector('tr.precios')).toBeNull();
    };
    // Sin vehículo completo: suma y Cotizar deshabilitados; la tabla muestra solo coberturas.
    expect(bloque().disabled).toBe(true);
    expect(suma().matches(':disabled')).toBe(true);
    expect(boton(ctx, 'cotizar')!.matches(':disabled')).toBe(true);
    soloCoberturas();
    poner(ctx, 'uso', 'Particular');
    expect(bloque().disabled).toBe(true);
    poner(ctx, 'patente', 'abc123');
    expect(bloque().disabled).toBe(false);
    expect(suma().matches(':disabled')).toBe(false);
    // Si el vehículo deja de estar completo, el bloque vuelve a bloquearse.
    poner(ctx, 'anio', '2017');
    expect(bloque().disabled).toBe(true);
    expect(boton(ctx, 'cotizar')!.matches(':disabled')).toBe(true);
    soloCoberturas();
  });

  // CA-FE-42
  it('FE: showsBackLinkToQuotes (CA-FE-42)', async () => {
    const ctx = await abrir();
    const enlace = ctx.el.querySelector('a.volver') as HTMLAnchorElement;
    expect(enlace.getAttribute('href')).toBe('/cotizaciones');
    expect(enlace.textContent).toContain('Volver a Mis cotizaciones');
    const titulo = ctx.el.querySelector('h2') as HTMLElement;
    expect(enlace.compareDocumentPosition(titulo) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  });

  it('FE: rejectsSumOutsideRange_S5', async () => {
    const ctx = await completo();
    expect(boton(ctx, 'cotizar')!.disabled).toBe(false);
    poner(ctx, 'suma', '8639999');
    expect(texto(ctx)).toContain('La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000');
    expect(boton(ctx, 'cotizar')!.disabled).toBe(true);
  });

  // CA-FE-12
  it('FE: quoteButtonNeedsClientVehicleAndValidSum (CA-FE-12)', async () => {
    const ctx = await completo(false);
    // Falta la patente: vehículo incompleto.
    expect(boton(ctx, 'cotizar')!.disabled).toBe(true);
    poner(ctx, 'patente', 'ABC123');
    // Con todo completo queda habilitado, sin haber elegido plan.
    expect(boton(ctx, 'cotizar')!.disabled).toBe(false);
    expect(radios(ctx).every((r) => r.checked === false)).toBe(true);
    // Suma fuera de rango o vacía: deshabilitado.
    poner(ctx, 'suma', '8639999');
    expect(boton(ctx, 'cotizar')!.disabled).toBe(true);
    poner(ctx, 'suma', '');
    expect(boton(ctx, 'cotizar')!.disabled).toBe(true);
    poner(ctx, 'suma', '9000000');
    expect(boton(ctx, 'cotizar')!.disabled).toBe(false);
  });

  // CA-FE-13
  it('FE: showsBreakdownAfterQuote (CA-FE-13)', async () => {
    const ctx = await conPrecios();
    elegirPlan(ctx, 'TERCEROS_COMPLETO');
    const req = ctx.http.expectOne(esCalcular);
    expect(req.request.body).toEqual({
      tipoDocumento: 'DNI', numeroDocumento: '30123456',
      tipoVehiculo: 'AUTO', anioFabricacion: 2018, versionId: 31,
      tipoUso: 'PARTICULAR', patente: 'ABC123',
      plan: 'TERCEROS_COMPLETO', sumaAsegurada: 10800000,
    });
    req.flush(CALCULO);
    ctx.harness.detectChanges();
    const t = (ctx.el.querySelector('#resultado') as HTMLElement).textContent ?? '';
    for (const s of ['Base del plan', 'Factor geográfico', '1,20', '$ 32.400,00', '$ 46.332,00', '$ 9.729,72', '$ 56.061,72']) {
      expect(t).toContain(s);
    }
    expect(boton(ctx, 'guardar')).not.toBeNull();
    // Visual: el total mensual va último, a la derecha de prima e impuestos.
    const resumen = ctx.el.querySelector('#resultado .resumen-precio') as HTMLElement;
    expect(resumen.lastElementChild?.classList.contains('resumen-total')).toBe(true);
  });

  // CA-FE-14
  it('FE: changingAnyDataClearsPricesResultAndSave (CA-FE-14)', async () => {
    const ctx = await cotizado();
    const sinNada = () => {
      expect(ctx.el.querySelector('tr.precios')).toBeNull();
      expect(ctx.el.querySelector('#resultado')).toBeNull();
      expect(boton(ctx, 'guardar')).toBeNull();
      expect(radios(ctx).every((r) => r.disabled && !r.checked)).toBe(true);
    };
    const recotizar = () => {
      cotizarPrecios(ctx);
      elegirPlan(ctx, 'TERCEROS_COMPLETO');
      ctx.http.expectOne(esCalcular).flush(CALCULO);
      ctx.harness.detectChanges();
      expect(ctx.el.querySelector('#resultado')).not.toBeNull();
    };
    // Suma.
    poner(ctx, 'suma', '9000000');
    sinNada();
    recotizar();
    // Vehículo.
    poner(ctx, 'patente', 'ABD123');
    sinNada();
    recotizar();
    // Cliente.
    poner(ctx, 'numero', '30123457');
    sinNada();
    ctx.http.expectNone(esComparar);
    ctx.http.expectNone(esCalcular);
  });

  it('FE: neverComputesPrice', async () => {
    const ctx = await cotizado({
      ...CALCULO,
      desglose: [{ concepto: 'Base del plan', factor: null, importe: 1.0 }],
      primaMensual: 1.0,
      impuestos: 0.21,
      totalMensual: 1.21,
    });
    const t = (ctx.el.querySelector('#resultado') as HTMLElement).textContent ?? '';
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
    const ctx = await conPrecios();
    elegirPlan(ctx, 'TERCEROS_COMPLETO');
    ctx.http.expectOne(esCalcular).flush(
      { codigo: 'SUMA_FUERA_DE_RANGO', mensaje: 'Mensaje de la API', campo: 'sumaAsegurada' },
      { status: 422, statusText: 'Unprocessable Entity' },
    );
    ctx.harness.detectChanges();
    expect(ctx.el.querySelector('#error-cotizar')?.textContent).toContain('Mensaje de la API');
    expect(boton(ctx, 'guardar')).toBeNull();
  });

  it('FE: showsCompareErrorAsReceived', async () => {
    const ctx = await completo();
    boton(ctx, 'cotizar')!.click();
    ctx.http.expectOne(esComparar).flush(
      { codigo: 'SUMA_FUERA_DE_RANGO', mensaje: 'Mensaje de la API', campo: 'sumaAsegurada' },
      { status: 422, statusText: 'Unprocessable Entity' },
    );
    ctx.harness.detectChanges();
    expect(ctx.el.querySelector('#bloque-plan [role="alert"]')?.textContent).toContain('Mensaje de la API');
    expect(ctx.el.querySelector('tr.precios')).toBeNull();
    expect(radios(ctx).every((r) => r.disabled)).toBe(true);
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

  // CA-FE-30
  it('FE: showsPricePerPlan_P6 (CA-FE-30)', async () => {
    const ctx = await completo();
    boton(ctx, 'cotizar')!.click();
    const req = ctx.http.expectOne(esComparar);
    expect(req.request.body).toEqual({
      tipoDocumento: 'DNI', numeroDocumento: '30123456',
      tipoVehiculo: 'AUTO', anioFabricacion: 2018, versionId: 31,
      tipoUso: 'PARTICULAR', patente: 'ABC123', sumaAsegurada: 10800000,
    });
    req.flush(COMPARACION);
    ctx.harness.detectChanges();
    expect(celdas(ctx, 'tr.precios')).toEqual(['$ 22.424,69', '$ 56.061,72', '$ 100.911,10']);
    expect(celdas(ctx, 'tr.prima')).toEqual(['$ 18.532,80', '$ 46.332,00', '$ 83.397,60']);
    expect(celdas(ctx, 'tr.impuestos')).toEqual(['$ 3.891,89', '$ 9.729,72', '$ 17.513,50']);
    expect(ctx.el.querySelector('tr.prima th')?.textContent).toContain('Prima mensual');
    expect(ctx.el.querySelector('tr.impuestos th')?.textContent).toContain('Impuestos');
    // Recién con precios se habilita elegir plan.
    expect(radios(ctx).every((r) => !r.disabled)).toBe(true);
  });

  // CA-FE-31
  it('FE: noPricesBeforeQuote_P6 (CA-FE-31)', async () => {
    const incompleto = await completo(false);
    incompleto.http.expectNone(esComparar);
    expect(incompleto.el.querySelectorAll('tbody tr.cobertura').length).toBe(7);
    expect(incompleto.el.querySelector('tr.precios')).toBeNull();
    expect(radios(incompleto).length).toBe(3);
    expect(radios(incompleto).every((r) => r.disabled)).toBe(true);
    // Con todo completo, tampoco hay precios ni pedido hasta pulsar Cotizar.
    poner(incompleto, 'patente', 'ABC123');
    incompleto.http.expectNone(esComparar);
    expect(incompleto.el.querySelectorAll('tbody tr.cobertura').length).toBe(7);
    expect(incompleto.el.querySelector('tr.precios')).toBeNull();
    expect(incompleto.el.querySelector('tr.prima')).toBeNull();
    expect(radios(incompleto).every((r) => r.disabled)).toBe(true);
    expect(texto(incompleto)).not.toContain('22.424');
  });

  // CA-FE-32
  it('FE: changingSumClearsPricesAndRequiresQuote_P6 (CA-FE-32)', async () => {
    const ctx = await conPrecios();
    elegirPlan(ctx, 'TERCEROS_COMPLETO');
    ctx.http.expectOne(esCalcular).flush(CALCULO);
    ctx.harness.detectChanges();
    poner(ctx, 'suma', '9000000');
    expect(ctx.el.querySelector('tr.precios')).toBeNull();
    expect(ctx.el.querySelector('#resultado')).toBeNull();
    ctx.http.expectNone(esComparar); // no vuelve a pedir comparar solo
    cotizarPrecios(ctx, {
      suma: { ...COMPARACION.suma, asegurada: 9000000 },
      planes: COMPARACION.planes.map((p) => ({ ...p, totalMensual: 1000.5 })),
    });
    expect(celdas(ctx, 'tr.precios')).toEqual(['$ 1.000,50', '$ 1.000,50', '$ 1.000,50']);
  });

  // CA-FE-33
  it('FE: selectsSinglePlan_P1 (CA-FE-33)', async () => {
    const ctx = await conPrecios();
    elegirPlan(ctx, 'TERCEROS_COMPLETO');
    ctx.http.expectOne(esCalcular).flush(CALCULO);
    // Cambiar de plan vuelve a calcular, sin volver a comparar.
    elegirPlan(ctx, 'TODO_RIESGO');
    ctx.http.expectNone(esComparar);
    const req = ctx.http.expectOne(esCalcular);
    expect((req.request.body as { plan: string }).plan).toBe('TODO_RIESGO');
    expect(radios(ctx).length).toBe(3);
    expect(radios(ctx).filter((r) => r.checked).length).toBe(1);
    expect(radios(ctx)[2].checked).toBe(true);
  });

  it('FE: showsNoServerMessageOnQuote', async () => {
    const ctx = await conPrecios();
    elegirPlan(ctx, 'TERCEROS_COMPLETO');
    ctx.http.expectOne(esCalcular).error(new ProgressEvent('error'));
    ctx.harness.detectChanges();
    expect(ctx.el.querySelector('#error-cotizar')?.textContent).toContain(
      'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.',
    );
  });
});
