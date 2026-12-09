import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NxButtonModule } from '@allianz/ng-aquila/button';
import { NxDropdownModule } from '@allianz/ng-aquila/dropdown';
import { NxFormfieldModule } from '@allianz/ng-aquila/formfield';
import { NxHeadlineModule } from '@allianz/ng-aquila/headline';
import { NxTableModule } from '@allianz/ng-aquila/table';
import { CotizacionService, PaginaCotizaciones } from '../../core/api/cotizacion.service';
import { PesosPipe } from '../../shared/importes';
import { etiquetaEstadoCotizacion, etiquetaTipoVehiculo, variantePill } from '../../shared/presentacion';

/** HU-14: Mis cotizaciones (Manual 5.5). El orden lo define el servidor. */
@Component({
  selector: 'app-cotizaciones',
  imports: [
    DatePipe,
    RouterLink,
    PesosPipe,
    NxButtonModule,
    NxDropdownModule,
    NxFormfieldModule,
    NxHeadlineModule,
    NxTableModule,
  ],
  templateUrl: './cotizaciones.html',
  styleUrl: './cotizaciones.css',
})
export class Cotizaciones {
  private readonly servicio = inject(CotizacionService);

  // Tamaños ofrecidos: nunca más de 100 (D-23).
  protected readonly estado = etiquetaEstadoCotizacion;
  protected readonly variante = variantePill;
  protected readonly tipo = etiquetaTipoVehiculo;
  protected readonly tamanos = [20, 50, 100];
  protected readonly pagina = signal<PaginaCotizaciones | null>(null);
  protected readonly size = signal(20);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.cargar(0);
  }

  protected cargar(page: number): void {
    this.error.set(null);
    this.servicio.listar(page, this.size()).subscribe({
      next: (p) => this.pagina.set(p),
      error: (e: HttpErrorResponse) =>
        // Mensaje de la API, sin reescribirlo.
        this.error.set(
          e.error?.mensaje ??
            'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.',
        ),
    });
  }

  protected cambiarTamanio(valor: number): void {
    this.size.set(valor);
    this.cargar(0);
  }
}
