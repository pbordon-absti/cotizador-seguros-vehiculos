import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NxButtonModule } from '@allianz/ng-aquila/button';
import { errorComoJson, guardarArchivo } from '../../shared/descarga';
import { NxHeadlineModule } from '@allianz/ng-aquila/headline';
import { Poliza, PolizaService } from '../../core/api/poliza.service';
import { formatearFecha } from '../../shared/fechas';
import { PesosPipe } from '../../shared/importes';
import { descripcionVehiculo, nombreCliente, variantePill } from '../../shared/presentacion';

const SIN_SERVIDOR =
  'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.';

/** Estado de la póliza como lo muestra el Manual 8.2. */
const ESTADOS: Record<string, string> = { ACTIVE: 'Activa', EXPIRED: 'Vencida' };

/** Detalle de póliza (Manual 5.4, HU-19): solo lectura. */
@Component({
  selector: 'app-poliza',
  imports: [PesosPipe, RouterLink, NxButtonModule, NxHeadlineModule],
  template: `
    <main class="pagina">
      <a class="volver" routerLink="/cotizaciones"><svg class="volver__icono" viewBox="0 0 20 20" width="18" height="18" aria-hidden="true" focusable="false"><path d="M12.5 4.5 7 10l5.5 5.5" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg><span>Volver a Mis cotizaciones</span></a>
      @if (mensaje) {
        <p role="status" class="aviso aviso--exito">{{ mensaje }}</p>
      }
      @if (error(); as e) {
        <p role="alert" class="aviso aviso--error">{{ e }}</p>
      }
      @if (poliza(); as p) {
        <h2 nxHeadline="subsection-large">Póliza {{ p.numero }}</h2>
        <section class="tarjeta">
        <dl class="datos datos--grilla">
          <div><dt>Número</dt><dd>{{ p.numero }}</dd></div>
          <div><dt>Estado</dt><dd><span class="pill pill--{{ variante() }}">{{ estado() }}</span></dd></div>
          <div><dt>Inicio</dt><dd>{{ fecha(p.fechaInicio) }}</dd></div>
          <div><dt>Fin</dt><dd>{{ fecha(p.fechaFin) }}</dd></div>
          <div><dt>Cotización de origen</dt><dd><a [routerLink]="['/cotizaciones', p.cotizacion.id]">{{ p.cotizacion.numero }}</a></dd></div>
          <div><dt>Cliente</dt><dd>{{ cliente() }}</dd></div>
          <div><dt>Vehículo</dt><dd>{{ vehiculo() }}</dd></div>
          <div><dt>Plan</dt><dd><span class="pill pill--dato pill--plan">{{ p.plan.nombre }}</span></dd></div>
          <div><dt>Suma asegurada</dt><dd>{{ p.suma.asegurada | pesos }}</dd></div>
        </dl>
        </section>
        <dl class="resumen-precio">
          <div><dt>Prima mensual</dt><dd>{{ p.primaMensual | pesos }}</dd></div>
          <div><dt>Impuestos</dt><dd>{{ p.impuestos | pesos }}</dd></div>
          <div class="resumen-total"><dt>Total mensual</dt><dd>{{ p.totalMensual | pesos }}</dd></div>
        </dl>
        <div class="acciones">
          <button nxButton="secondary" type="button" id="descargar-pdf" [disabled]="descargando()" (click)="descargarPdf()">
            Descargar PDF
          </button>
        </div>
        @if (errorPdf(); as e) {
          <p role="alert" class="aviso aviso--error">{{ e }}</p>
        }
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

  protected readonly variante = computed(() => variantePill(this.poliza()?.estado ?? ''));
  protected readonly estado = computed(() => {
    const e = this.poliza()?.estado ?? '';
    return ESTADOS[e] ?? e;
  });
  protected readonly cliente = computed(() => nombreCliente(this.poliza()!.cliente));
  protected readonly vehiculo = computed(() => descripcionVehiculo(this.poliza()!.vehiculo));

  protected readonly descargando = signal(false);
  protected readonly errorPdf = signal<string | null>(null);
  private readonly servicio = inject(PolizaService);

  constructor() {
    const id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
    this.servicio
      .detalle(id)
      .subscribe({
        next: (p) => this.poliza.set(p),
        // 404 POLIZA_NO_ENCONTRADA: se muestra el mensaje de la API tal cual.
        error: (e: HttpErrorResponse) => this.error.set(e.error?.mensaje ?? SIN_SERVIDOR),
      });
  }

  // PD1: siempre disponible; PD3: el error de la API se muestra tal cual.
  protected descargarPdf(): void {
    const p = this.poliza();
    if (!p || this.descargando()) return;
    this.descargando.set(true);
    this.errorPdf.set(null);
    this.servicio.descargarPdf(p.id, p.numero).subscribe({
      next: (archivo) => {
        guardarArchivo(archivo);
        this.descargando.set(false);
      },
      error: async (e: HttpErrorResponse) => {
        const json = await errorComoJson(e);
        this.errorPdf.set(json.error?.mensaje ?? SIN_SERVIDOR);
        this.descargando.set(false);
      },
    });
  }

  protected fecha(iso: string): string {
    return formatearFecha(iso);
  }
}
