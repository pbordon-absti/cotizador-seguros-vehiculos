import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Detalle } from './detalle';
import { environment } from '../../../../environments/environment';

describe('Detalle de cotización (versión mínima)', () => {
  it('FE: showsSavedMessageAndNumber', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'cotizaciones/:id', component: Detalle }]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigate(['/cotizaciones', 1], {
      state: { mensaje: 'Cotización COT-2026-000001 guardada' },
    });
    TestBed.inject(HttpTestingController)
      .expectOne(`${environment.apiUrl}/api/cotizaciones/1`)
      .flush({ id: 1, numero: 'COT-2026-000001', estado: 'CALCULATED' });
    harness.detectChanges();
    const texto = (harness.routeNativeElement as HTMLElement).textContent ?? '';
    expect(texto).toContain('Cotización COT-2026-000001 guardada');
    expect(texto).toContain('COT-2026-000001');
  });
});
