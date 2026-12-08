import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Cotizacion, CotizacionService } from '../../../core/api/cotizacion.service';

/**
 * Detalle mínimo de la cotización: mensaje de guardado y número.
 * La completa HU-18 (etapa 9): desglose, estado y botón Emitir póliza.
 */
@Component({
  selector: 'app-detalle',
  template: `
    <main>
      @if (mensaje) {
        <p role="status">{{ mensaje }}</p>
      }
      @if (error(); as e) {
        <p role="alert" class="error">{{ e }}</p>
      }
      @if (cotizacion(); as c) {
        <h2>Cotización {{ c.numero }}</h2>
      }
    </main>
  `,
})
export class Detalle {
  // El mensaje llega por el estado de la navegación (no se repite al recargar).
  protected readonly mensaje: string | undefined =
    inject(Router).getCurrentNavigation()?.extras.state?.['mensaje'];
  protected readonly cotizacion = signal<Cotizacion | null>(null);
  protected readonly error = signal<string | null>(null);

  constructor() {
    const id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
    inject(CotizacionService)
      .detalle(id)
      .subscribe({
        next: (c) => this.cotizacion.set(c),
        error: (e: HttpErrorResponse) =>
          this.error.set(
            e.error?.mensaje ??
              'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.',
          ),
      });
  }
}
