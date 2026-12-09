import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Detalle } from './detalle';
import { PolizaDetalle } from '../../polizas/poliza';
import { HOY } from '../../../shared/fechas';
import { environment } from '../../../../environments/environment';

const API = environment.apiUrl;

/** Cotización de CA-COT-24 (tras CA-COT-01), con la forma de api.md. */
function cotizacion(estado: string, poliza: { id: number; numero: string } | null = null) {
  return {
    id: 1,
    numero: 'COT-2026-000001',
    estado,
    creadaEn: '2026-11-19T10:00:00-03:00',
    venceEl: '2026-12-04',
    poliza,
    cliente: {
      id: 1, tipoDocumento: 'DNI', numeroDocumento: '30123456',
      nombre: 'Lucía', apellido: 'Fernández', razonSocial: null,
    },
    vehiculo: {
      tipo: 'AUTO', marca: 'Volkswagen', modelo: 'Gol', version: '1.6 Trendline',
      anioFabricacion: 2020, antiguedad: 6, patente: 'AB123CD', tipoUso: 'PARTICULAR',
    },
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
}

describe('Detalle de cotización', () => {
  let harness: RouterTestingHarness;
  let http: HttpTestingController;

  async function abrir(
    estado: string,
    poliza: { id: number; numero: string } | null = null,
    state?: Record<string, string>,
  ) {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'cotizaciones/:id', component: Detalle },
          { path: 'polizas/:id', component: PolizaDetalle },
        ]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: HOY, useValue: () => '2026-11-19' },
      ],
    });
    harness = await RouterTestingHarness.create();
    http = TestBed.inject(HttpTestingController);
    await TestBed.inject(Router).navigate(['/cotizaciones', 1], { state });
    http.expectOne(`${API}/api/cotizaciones/1`).flush(cotizacion(estado, poliza));
    harness.detectChanges();
  }

  const el = () => harness.routeNativeElement as HTMLElement;
  const boton = () => el().querySelector('#emitir') as HTMLButtonElement;
  const botonPdf = () => el().querySelector('#descargar-pdf') as HTMLButtonElement;

  it('FE: showsSavedMessageAndNumber', async () => {
    await abrir('CALCULATED', null, { mensaje: 'Cotización COT-2026-000001 guardada' });
    expect(el().textContent).toContain('Cotización COT-2026-000001 guardada');
    expect(el().textContent).toContain('COT-2026-000001');
  });

  // CA-FE-27
  it('FE: showsQuoteDetail_5_3', async () => {
    await abrir('CALCULATED');
    const t = el().textContent ?? '';
    expect(t).toContain('COT-2026-000001');
    expect(t).toContain('Calculada');
    expect(t).toContain('19/11/2026');
    expect(t).toContain('04/12/2026');
    expect(t).toContain('Lucía Fernández');
    expect(t).toContain('Volkswagen Gol');
    expect(t).toContain('Terceros completo');
    expect(t).toContain('$ 10.800.000,00');
    for (const c of ['Base del plan', 'Factor geográfico', 'Factor de uso', 'Factor de antigüedad', 'Factor de edad']) {
      expect(t).toContain(c);
    }
    expect(t).toContain('1,20');
    expect(t).toContain('1,30');
    expect(t).toContain('$ 46.332,00');
    expect(t).toContain('$ 9.729,72');
    expect(t).toContain('$ 56.061,72');
    expect(el().querySelectorAll('input:not(dialog input), textarea, select').length).toBe(0);
  });

  // CA-FE-17
  it('FE: emitEnabledWhenCalculated', async () => {
    await abrir('CALCULATED');
    expect(boton().disabled).toBeFalse();
  });

  // CA-FE-18
  it('FE: emitDisabledWhenNotCalculated', async () => {
    await abrir('EXPIRED');
    expect(boton().disabled).toBeTrue();
    TestBed.resetTestingModule();
    await abrir('EMITTED', { id: 9, numero: 'POL-2026-000001' });
    expect(boton().disabled).toBeTrue();
    const enlace = el().querySelector('a[href="/polizas/9"]');
    expect(enlace?.textContent).toContain('POL-2026-000001');
  });

  // CA-FE-19
  it('FE: startDateDialogLimits_E4', async () => {
    await abrir('CALCULATED');
    boton().click();
    harness.detectChanges();
    const dialogo = el().querySelector('dialog') as HTMLDialogElement;
    const fecha = dialogo.querySelector('input[type=date]') as HTMLInputElement;
    expect(dialogo.open).toBeTrue();
    expect(fecha.value).toBe('2026-11-19');
    expect(fecha.min).toBe('2026-11-19');
    expect(fecha.max).toBe('2026-12-19');
    dialogo.close();
  });

  // CA-FE-39
  it('FE: blocksInvalidStartDate (CA-FE-39)', async () => {
    await abrir('CALCULATED');
    boton().click();
    harness.detectChanges();
    const fecha = el().querySelector('#fecha-inicio') as HTMLInputElement;
    const confirmar = el().querySelector('#confirmar-emision') as HTMLButtonElement;
    const poner = (v: string) => {
      fecha.value = v;
      fecha.dispatchEvent(new Event('input'));
      harness.detectChanges();
    };
    const mensaje = 'La fecha de inicio debe estar entre hoy y los próximos 30 días';
    for (const invalida of ['2026-11-18', '2026-12-20', '']) {
      poner(invalida);
      expect(confirmar.disabled).withContext(invalida).toBeTrue();
      expect(el().querySelector('dialog [role=alert]')?.textContent).toContain(mensaje);
      confirmar.click();
      http.expectNone(`${API}/api/cotizaciones/1/poliza`);
    }
    // Los bordes (hoy y hoy + 30) son válidos.
    for (const valida of ['2026-11-19', '2026-12-19']) {
      poner(valida);
      expect(confirmar.disabled).withContext(valida).toBeFalse();
      expect(el().querySelector('dialog [role=alert]')).toBeNull();
    }
    (el().querySelector('dialog') as HTMLDialogElement).close();
  });

  // CA-FE-42
  it('FE: showsBackLinkToQuotes (CA-FE-42)', async () => {
    await abrir('CALCULATED');
    const enlace = el().querySelector('a.volver') as HTMLAnchorElement;
    expect(enlace.getAttribute('href')).toBe('/cotizaciones');
    expect(enlace.textContent).toContain('Volver a Mis cotizaciones');
    const titulo = el().querySelector('h2') as HTMLElement;
    expect(enlace.compareDocumentPosition(titulo) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    // Visual: el total mensual va último (a la derecha).
    expect(el().querySelector('.resumen-precio')?.lastElementChild?.classList.contains('resumen-total')).toBeTrue();
  });

  // CA-FE-38: si el navegador no ve Content-Disposition (CORS), el nombre es el número de la cotización
  it('FE: pdfNameFallsBackToQuoteNumber (CA-FE-38)', async () => {
    await abrir('CALCULATED');
    spyOn(URL, 'createObjectURL').and.returnValue('blob:x');
    spyOn(URL, 'revokeObjectURL');
    let nombre = '';
    spyOn(HTMLAnchorElement.prototype, 'click').and.callFake(function (this: HTMLAnchorElement) {
      nombre = this.download;
    });
    botonPdf().click();
    http.expectOne(`${API}/api/cotizaciones/1/pdf`).flush(new Blob(['%PDF'], { type: 'application/pdf' }));
    expect(nombre).toBe('COT-2026-000001.pdf');
  });

  // CA-FE-20
  it('FE: emitSendsSingleRequest_E2', async () => {
    await abrir('CALCULATED');
    boton().click();
    harness.detectChanges();
    const confirmar = el().querySelector('#confirmar-emision') as HTMLButtonElement;
    confirmar.click();
    confirmar.click();
    harness.detectChanges();
    expect(confirmar.disabled).toBeTrue();
    const req = http.expectOne(`${API}/api/cotizaciones/1/poliza`);
    expect(req.request.body).toEqual({ fechaInicio: '2026-11-19' });
    req.flush({ id: 9, numero: 'POL-2026-000001' }, { status: 201, statusText: 'Created' });
    await harness.fixture.whenStable();
    http.expectOne(`${API}/api/polizas/9`).flush({
      ...cotizacion('EMITTED'), id: 9, numero: 'POL-2026-000001', estado: 'ACTIVE',
      fechaInicio: '2026-11-19', fechaFin: '2027-11-19', cotizacion: { id: 1, numero: 'COT-2026-000001' },
    } as object);
    expect(TestBed.inject(Router).url).toBe('/polizas/9');
  });

  // CA-FE-21
  it('FE: showsApiMessageAsIs', async () => {
    await abrir('CALCULATED');
    boton().click();
    harness.detectChanges();
    (el().querySelector('#confirmar-emision') as HTMLButtonElement).click();
    http.expectOne(`${API}/api/cotizaciones/1/poliza`).flush(
      { codigo: 'COTIZACION_VENCIDA', mensaje: 'La cotización está vencida. Generá una nueva' },
      { status: 409, statusText: 'Conflict' },
    );
    harness.detectChanges();
    expect(el().querySelector('dialog [role=alert]')?.textContent).toContain(
      'La cotización está vencida. Generá una nueva',
    );
    expect((el().querySelector('#confirmar-emision') as HTMLButtonElement).disabled).toBeFalse();
    (el().querySelector('dialog') as HTMLDialogElement).close();
  });

  // CA-FE-34: habilitado en cualquier estado (también vencida o emitida)
  it('FE: downloadsQuotePdf_PD1', async () => {
    await abrir('EXPIRED');
    expect(botonPdf().textContent).toContain('Descargar PDF');
    expect(botonPdf().disabled).toBeFalse();
    spyOn(URL, 'createObjectURL').and.returnValue('blob:x');
    spyOn(URL, 'revokeObjectURL');
    let nombre = '';
    spyOn(HTMLAnchorElement.prototype, 'click').and.callFake(function (this: HTMLAnchorElement) {
      nombre = this.download;
    });
    botonPdf().click();
    harness.detectChanges();
    expect(botonPdf().disabled).toBeTrue();
    const req = http.expectOne(`${API}/api/cotizaciones/1/pdf`);
    expect(req.request.method).toBe('GET');
    expect(req.request.responseType).toBe('blob');
    req.flush(new Blob(['%PDF'], { type: 'application/pdf' }), {
      headers: { 'Content-Disposition': 'attachment; filename="COT-2026-000001.pdf"' },
    });
    harness.detectChanges();
    expect(nombre).toBe('COT-2026-000001.pdf');
    expect(URL.revokeObjectURL).toHaveBeenCalled();
    expect(botonPdf().disabled).toBeFalse();
    TestBed.resetTestingModule();
    await abrir('EMITTED', { id: 9, numero: 'POL-2026-000001' });
    expect(botonPdf().disabled).toBeFalse();
  });

  // CA-FE-36
  it('FE: showsPdfErrorAsIs_PD3', async () => {
    await abrir('CALCULATED');
    botonPdf().click();
    http.expectOne(`${API}/api/cotizaciones/1/pdf`).flush(
      new Blob([JSON.stringify({ codigo: 'COTIZACION_NO_ENCONTRADA', mensaje: 'Cotización no encontrada' })], { type: 'application/json' }),
      { status: 404, statusText: 'Not Found' },
    );
    await new Promise((r) => setTimeout(r, 50));
    harness.detectChanges();
    expect(el().querySelector('main > [role=alert]')?.textContent).toContain('Cotización no encontrada');
    expect(botonPdf().disabled).toBeFalse();
  });
});
