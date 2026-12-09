import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { PolizaDetalle } from './poliza';
import { environment } from '../../../environments/environment';

describe('Detalle de póliza', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'polizas/:id', component: PolizaDetalle }]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });
  });

  // CA-FE-26 (póliza de CA-EMI-01)
  it('FE: showsPolicyDetail_5_4', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigate(['/polizas', 1], {
      state: { mensaje: 'Póliza POL-2026-000001 emitida correctamente' },
    });
    TestBed.inject(HttpTestingController).expectOne(`${environment.apiUrl}/api/polizas/1`).flush({
      id: 1, numero: 'POL-2026-000001', estado: 'ACTIVE',
      fechaInicio: '2026-11-20', fechaFin: '2027-11-20',
      cotizacion: { id: 1, numero: 'COT-2026-000001' },
      cliente: { id: 1, tipoDocumento: 'DNI', numeroDocumento: '30123456', nombre: 'Lucía', apellido: 'Fernández', razonSocial: null },
      vehiculo: { tipo: 'AUTO', marca: 'Volkswagen', modelo: 'Gol', version: '1.6 Trendline', anioFabricacion: 2020, antiguedad: 6, patente: 'AB123CD', tipoUso: 'PARTICULAR' },
      plan: { codigo: 'TERCEROS_COMPLETO', nombre: 'Terceros completo', tasaMensual: 0.0025 },
      suma: { asegurada: 10800000, sugerida: 10800000, minima: 8640000, maxima: 12960000 },
      primaMensual: 46332.0, impuestos: 9729.72, totalMensual: 56061.72,
    });
    harness.detectChanges();
    const el = harness.routeNativeElement as HTMLElement;
    const t = el.textContent ?? '';
    expect(t).toContain('Póliza POL-2026-000001 emitida correctamente');
    expect(t).toContain('POL-2026-000001');
    expect(t).toContain('Activa');
    expect(t).toContain('20/11/2026');
    expect(t).toContain('20/11/2027');
    expect(el.querySelector('a[href="/cotizaciones/1"]')?.textContent).toContain('COT-2026-000001');
    expect(t).toContain('Lucía Fernández');
    expect(t).toContain('Volkswagen Gol');
    expect(t).toContain('Terceros completo');
    expect(t).toContain('$ 10.800.000,00');
    expect(t).toContain('$ 46.332,00');
    expect(t).toContain('$ 9.729,72');
    expect(t).toContain('$ 56.061,72');
    expect(el.querySelectorAll('input, textarea, select, button:not(#descargar-pdf)').length).toBe(0);
  });

  async function abrirPoliza() {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigate(['/polizas', 1]);
    const http = TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/api/polizas/1`).flush({
      id: 1, numero: 'POL-2026-000001', estado: 'EXPIRED',
      fechaInicio: '2026-11-20', fechaFin: '2027-11-20',
      cotizacion: { id: 1, numero: 'COT-2026-000001' },
      cliente: { id: 1, tipoDocumento: 'DNI', numeroDocumento: '30123456', nombre: 'Lucía', apellido: 'Fernández', razonSocial: null },
      vehiculo: { tipo: 'AUTO', marca: 'Volkswagen', modelo: 'Gol', version: '1.6 Trendline', anioFabricacion: 2020, antiguedad: 6, patente: 'AB123CD', tipoUso: 'PARTICULAR' },
      plan: { codigo: 'TERCEROS_COMPLETO', nombre: 'Terceros completo', tasaMensual: 0.0025 },
      suma: { asegurada: 10800000, sugerida: 10800000, minima: 8640000, maxima: 12960000 },
      primaMensual: 46332.0, impuestos: 9729.72, totalMensual: 56061.72,
    });
    harness.detectChanges();
    return { harness, http };
  }

  // CA-FE-35
  it('FE: downloadsPolicyPdf_PD1', async () => {
    const { harness, http } = await abrirPoliza();
    const el = harness.routeNativeElement as HTMLElement;
    const boton = el.querySelector('#descargar-pdf') as HTMLButtonElement;
    expect(boton.textContent).toContain('Descargar PDF');
    expect(boton.disabled).toBeFalse();
    spyOn(URL, 'createObjectURL').and.returnValue('blob:x');
    spyOn(URL, 'revokeObjectURL');
    let nombre = '';
    spyOn(HTMLAnchorElement.prototype, 'click').and.callFake(function (this: HTMLAnchorElement) {
      nombre = this.download;
    });
    boton.click();
    harness.detectChanges();
    expect(boton.disabled).toBeTrue();
    const req = http.expectOne(`${environment.apiUrl}/api/polizas/1/pdf`);
    expect(req.request.method).toBe('GET');
    expect(req.request.responseType).toBe('blob');
    req.flush(new Blob(['%PDF'], { type: 'application/pdf' }), {
      headers: { 'Content-Disposition': 'attachment; filename="POL-2026-000001.pdf"' },
    });
    harness.detectChanges();
    expect(nombre).toBe('POL-2026-000001.pdf');
    expect(URL.revokeObjectURL).toHaveBeenCalled();
    expect(boton.disabled).toBeFalse();
  });

  // CA-FE-38: sin Content-Disposition visible (CORS), el nombre es el número de la póliza
  it('FE: pdfNameFallsBackToPolicyNumber (CA-FE-38)', async () => {
    const { harness, http } = await abrirPoliza();
    const el = harness.routeNativeElement as HTMLElement;
    spyOn(URL, 'createObjectURL').and.returnValue('blob:x');
    spyOn(URL, 'revokeObjectURL');
    let nombre = '';
    spyOn(HTMLAnchorElement.prototype, 'click').and.callFake(function (this: HTMLAnchorElement) {
      nombre = this.download;
    });
    (el.querySelector('#descargar-pdf') as HTMLButtonElement).click();
    http.expectOne(`${environment.apiUrl}/api/polizas/1/pdf`).flush(new Blob(['%PDF'], { type: 'application/pdf' }));
    expect(nombre).toBe('POL-2026-000001.pdf');
  });

  // CA-FE-42
  it('FE: showsBackLinkToQuotes (CA-FE-42)', async () => {
    const { harness } = await abrirPoliza();
    const el = harness.routeNativeElement as HTMLElement;
    const enlace = el.querySelector('a.volver') as HTMLAnchorElement;
    expect(enlace.getAttribute('href')).toBe('/cotizaciones');
    expect(enlace.textContent).toContain('Volver a Mis cotizaciones');
    const titulo = el.querySelector('h2') as HTMLElement;
    expect(enlace.compareDocumentPosition(titulo) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    expect(el.querySelector('.resumen-precio')?.lastElementChild?.classList.contains('resumen-total')).toBeTrue();
  });

  it('FE: showsPdfErrorAsIs_PD3 (póliza)', async () => {
    const { harness, http } = await abrirPoliza();
    const el = harness.routeNativeElement as HTMLElement;
    (el.querySelector('#descargar-pdf') as HTMLButtonElement).click();
    http.expectOne(`${environment.apiUrl}/api/polizas/1/pdf`).flush(
      new Blob([JSON.stringify({ codigo: 'POLIZA_NO_ENCONTRADA', mensaje: 'No encontramos la póliza solicitada' })], { type: 'application/json' }),
      { status: 404, statusText: 'Not Found' },
    );
    await new Promise((r) => setTimeout(r, 50));
    harness.detectChanges();
    expect(el.querySelector('[role=alert]')?.textContent).toContain('No encontramos la póliza solicitada');
  });
});
