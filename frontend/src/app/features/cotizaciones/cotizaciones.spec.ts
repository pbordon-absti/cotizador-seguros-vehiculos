import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Cotizaciones } from './cotizaciones';
import { environment } from '../../../environments/environment';

describe('Cotizaciones (Mis cotizaciones)', () => {
  const url = `${environment.apiUrl}/api/cotizaciones`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  /** 25 cotizaciones en total: la página 0 trae 20 y la 1 trae 5. */
  function pagina(page: number, size: number) {
    const desde = page * size;
    const cantidad = Math.max(0, Math.min(size, 25 - desde));
    const contenido = Array.from({ length: cantidad }, (_, i) => ({
      id: 100 - desde - i,
      numero: `COT-2026-${String(25 - desde - i).padStart(6, '0')}`,
      creadaEn: '2026-11-30T20:00:00-03:00',
      cliente: 'Lucía Fernández',
      vehiculo: { tipo: 'AUTO', marca: 'Volkswagen', modelo: 'Gol' },
      plan: 'Terceros completo',
      totalMensual: 56061.72,
      estado: 'CALCULATED',
    }));
    return { contenido, page, size, totalElementos: 25, totalPaginas: Math.ceil(25 / size) };
  }

  const pedido = (http: HttpTestingController, page: number, size: number) =>
    http.expectOne((r) => r.url === url && r.params.get('page') === `${page}` && r.params.get('size') === `${size}`);

  function abrir() {
    const fixture = TestBed.createComponent(Cotizaciones);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    pedido(http, 0, 20).flush(pagina(0, 20));
    fixture.detectChanges();
    return { fixture, http, el: fixture.nativeElement as HTMLElement };
  }

  const filas = (el: HTMLElement) => el.querySelectorAll('tbody tr');

  it('FE: showsMyQuotesTitle', () => {
    const { el } = abrir();
    expect(el.querySelector('h2')?.textContent).toContain('Mis cotizaciones');
    expect(el.querySelector('a[href="/cotizaciones/nueva"]')?.textContent).toContain('Nueva cotización');
  });

  it('FE: showsFirstPage_5_5', () => {
    const { el } = abrir();
    expect(filas(el).length).toBe(20);
    const primera = filas(el)[0].textContent ?? '';
    for (const t of [
      'COT-2026-000025', '30/11/2026', 'Lucía Fernández', 'Auto Volkswagen Gol',
      'Terceros completo', '$ 56.061,72', 'Calculada',
    ]) {
      expect(primera).toContain(t);
    }
    expect(filas(el)[0].querySelector('a')?.getAttribute('href')).toBe('/cotizaciones/100');
    expect(el.querySelector('#paginador')?.textContent).toContain('Página 1 de 2');
  });

  it('FE: requestsNextPage_5_5', () => {
    const { fixture, http, el } = abrir();
    (el.querySelector('#siguiente') as HTMLButtonElement).click();
    pedido(http, 1, 20).flush(pagina(1, 20));
    fixture.detectChanges();
    expect(filas(el).length).toBe(5);
    expect(el.querySelector('#paginador')?.textContent).toContain('Página 2 de 2');
  });

  it('FE: pageSizeCappedAt100_5_5', () => {
    const { fixture, http, el } = abrir();
    const tamanos = Array.from(el.querySelectorAll('#tamanio option')).map((o) => Number((o as HTMLOptionElement).value));
    expect(Math.max(...tamanos)).toBe(100);
    (el.querySelector('#siguiente') as HTMLButtonElement).click();
    pedido(http, 1, 20).flush(pagina(1, 20));
    fixture.detectChanges();
    const sel = el.querySelector('#tamanio') as HTMLSelectElement;
    sel.value = '100';
    sel.dispatchEvent(new Event('change'));
    pedido(http, 0, 100).flush(pagina(0, 100));
    fixture.detectChanges();
    expect(filas(el).length).toBe(25);
  });

  it('FE: showsEmptyListMessage_5_5', () => {
    const fixture = TestBed.createComponent(Cotizaciones);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    pedido(http, 0, 20).flush({ contenido: [], page: 0, size: 20, totalElementos: 0, totalPaginas: 0 });
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('Todavía no tenés cotizaciones');
    expect(el.querySelector('table')).toBeNull();
    expect(el.querySelector('#paginador')).toBeNull();
    expect(el.querySelector('a[href="/cotizaciones/nueva"]')?.textContent).toContain('Nueva cotización');
  });
});
