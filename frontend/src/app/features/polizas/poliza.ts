import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NxCardModule } from '@allianz/ng-aquila/card';
import { NxHeadlineModule } from '@allianz/ng-aquila/headline';
import { Poliza, PolizaService } from '../../core/api/poliza.service';
import { formatearFecha } from '../../shared/fechas';
import { PesosPipe } from '../../shared/importes';
import { descripcionVehiculo, nombreCliente } from '../../shared/presentacion';

const SIN_SERVIDOR =
  'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.';

/** Estado de la póliza como lo muestra el Manual 8.2. */
const ESTADOS: Record<string, string> = { ACTIVE: 'Activa', EXPIRED: 'Vencida' };

/** Detalle de póliza (Manual 5.4, HU-19): solo lectura. */
@Component({
  selector: 'app-poliza',
  imports: [PesosPipe, RouterLink, NxCardModule, NxHeadlineModule],
  template: `
    <main class="pagina">
      @if (mensaje) {
        <p role="status" class="aviso aviso--exito">{{ mensaje }}</p>
      }
      @if (error(); as e) {
        <p role="alert" class="aviso aviso--error">{{ e }}</p>
      }
      @if (poliza(); as p) {
        <h2 nxHeadline="subsection-large">Póliza {{ p.numero }}</h2>
        <nx-card class="tarjeta">
        <dl class="datos">
          <dt>Número</dt>
          <dd>{{ p.numero }}</dd>
          <dt>Estado</dt>
          <dd>{{ estado() }}</dd>
          <dt>Inicio</dt>
          <dd>{{ fecha(p.fechaInicio) }}</dd>
          <dt>Fin</dt>
          <dd>{{ fecha(p.fechaFin) }}</dd>
          <dt>Cotización de origen</dt>
          <dd><a [routerLink]="['/cotizaciones', p.cotizacion.id]">{{ p.cotizacion.numero }}</a></dd>
          <dt>Cliente</dt>
          <dd>{{ cliente() }}</dd>
          <dt>Vehículo</dt>
          <dd>{{ vehiculo() }}</dd>
          <dt>Plan</dt>
          <dd>{{ p.plan.nombre }}</dd>
          <dt>Suma asegurada</dt>
          <dd>{{ p.suma.asegurada | pesos }}</dd>
          <dt>Prima mensual</dt>
          <dd>{{ p.primaMensual | pesos }}</dd>
          <dt>Impuestos</dt>
          <dd>{{ p.impuestos | pesos }}</dd>
          <dt>Total mensual</dt>
          <dd>{{ p.totalMensual | pesos }}</dd>
        </dl>
        </nx-card>
      }
    </main>
  `,
})
export class PolizaDetalle {
  // El mensaje de emisión llega por el estado de la navegación.
  protected readonly mensaje: string | undefined =
    inject(Router).getCurrentNavigation()?.extras.state?.['mensaje'];
  protected readonly poliza = signal<Poliza | null>(null);
  protected readonly error = signal<string | null>(null);

  protected readonly estado = computed(() => {
    const e = this.poliza()?.estado ?? '';
    return ESTADOS[e] ?? e;
  });
  protected readonly cliente = computed(() => nombreCliente(this.poliza()!.cliente));
  protected readonly vehiculo = computed(() => descripcionVehiculo(this.poliza()!.vehiculo));

  constructor() {
    const id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
    inject(PolizaService)
      .detalle(id)
      .subscribe({
        next: (p) => this.poliza.set(p),
        // 404 POLIZA_NO_ENCONTRADA: se muestra el mensaje de la API tal cual.
        error: (e: HttpErrorResponse) => this.error.set(e.error?.mensaje ?? SIN_SERVIDOR),
      });
  }

  protected fecha(iso: string): string {
    return formatearFecha(iso);
  }
}
