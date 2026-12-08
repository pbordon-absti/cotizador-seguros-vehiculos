import { TestBed } from '@angular/core/testing';
import { Cotizaciones } from './cotizaciones';

describe('Cotizaciones (placeholder)', () => {
  it('FE: showsMyQuotesTitle', () => {
    const fixture = TestBed.createComponent(Cotizaciones);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).querySelector('h2')?.textContent).toContain(
      'Mis cotizaciones',
    );
  });
});
