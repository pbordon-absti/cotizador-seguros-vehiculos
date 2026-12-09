import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, computed, inject, signal, viewChild } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NxButtonModule } from '@allianz/ng-aquila/button';
import { NxFormfieldModule } from '@allianz/ng-aquila/formfield';
import { NxHeadlineModule } from '@allianz/ng-aquila/headline';
import { NxInputModule } from '@allianz/ng-aquila/input';
import { NxTableModule } from '@allianz/ng-aquila/table';
import { Cotizacion, CotizacionService } from '../../../core/api/cotizacion.service';
import { errorComoJson, guardarArchivo } from '../../../shared/descarga';
import { HOY, formatearFecha, sumarDias } from '../../../shared/fechas';
import { PesosPipe, formatearNumero } from '../../../shared/importes';
import { descripcionVehiculo, etiquetaEstadoCotizacion, nombreCliente, variantePill } from '../../../shared/presentacion';

const SIN_SERVIDOR =
  'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.';

/** Detalle de la cotización (Manual 5.3, HU-18): solo lectura y emisión de póliza. */
@Component({
  selector: 'app-detalle',
  imports: [
    PesosPipe,
    RouterLink,
    NxButtonModule,
    NxFormfieldModule,
    NxHeadlineModule,
    NxInputModule,
    NxTableModule,
  ],
  styles: `
    .poliza-enlace { margin: 0; font-weight: 500; }
    dialog form { display: grid; gap: var(--space-4); }
    dialog h3 { margin: 0; }
    dialog .acciones { justify-content: center; }
  `,

  template: `
    <main class="pagina">
      <a class="volver" routerLink="/cotizaciones"><svg class="volver__icono" viewBox="0 0 20 20" width="18" height="18" aria-hidden="true" focusable="false"><path d="M12.5 4.5 7 10l5.5 5.5" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg><span>Volver a Mis cotizaciones</span></a>
      @if (mensaje) {
        <p role="status" class="aviso aviso--exito">{{ mensaje }}</p>
      }
      @if (error(); as e) {
        <p role="alert" class="aviso aviso--error">{{ e }}</p>
      }
      @if (cotizacion(); as c) {
        <h2 nxHeadline="subsection-large">Cotización {{ c.numero }}</h2>
        <section class="tarjeta">
        <dl class="datos datos--grilla">
          <div><dt>Número</dt><dd>{{ c.numero }}</dd></div>
          <div><dt>Estado</dt><dd><span class="pill pill--{{ variante() }}">{{ estado() }}</span></dd></div>
          <div><dt>Creación</dt><dd>{{ fecha(c.creadaEn) }}</dd></div>
          <div><dt>Vencimiento</dt><dd>{{ fecha(c.venceEl) }}</dd></div>
          <div><dt>Cliente</dt><dd>{{ cliente() }}</dd></div>
          <div><dt>Vehículo</dt><dd>{{ vehiculo() }}</dd></div>
          <div><dt>Plan</dt><dd><span class="pill pill--dato pill--plan">{{ c.plan.nombre }}</span></dd></div>
          <div><dt>Suma asegurada</dt><dd>{{ c.suma.asegurada | pesos }}</dd></div>
        </dl>
        </section>

        <div class="tabla-wrap tabla-desglose">
        <table nxTable>
          <thead>
            <tr nxTableRow>
              <th nxHeaderCell>Concepto</th>
              <th nxHeaderCell class="col-factor">Factor</th>
              <th nxHeaderCell class="num">Importe</th>
            </tr>
          </thead>
          <tbody>
            @for (l of c.desglose; track $index) {
              <tr nxTableRow>
                <td nxTableCell>{{ l.concepto }}</td>
                <td nxTableCell class="col-factor">{{ factor(l.factor) }}</td>
                <td nxTableCell class="num">{{ l.importe | pesos }}</td>
              </tr>
            }
          </tbody>
        </table>
        </div>
        <dl class="resumen-precio">
          <div><dt>Prima mensual</dt><dd>{{ c.primaMensual | pesos }}</dd></div>
          <div><dt>Impuestos</dt><dd>{{ c.impuestos | pesos }}</dd></div>
          <div class="resumen-total"><dt>Total mensual</dt><dd>{{ c.totalMensual | pesos }}</dd></div>
        </dl>

        @if (c.poliza; as p) {
          <p class="poliza-enlace">Póliza: <a [routerLink]="['/polizas', p.id]">{{ p.numero }}</a></p>
        }

        <div class="acciones">
        <button nxButton="primary" type="button" id="emitir" [disabled]="!puedeEmitir()" (click)="abrirDialogo()">
          Emitir póliza
        </button>
        <button nxButton="secondary" type="button" id="descargar-pdf" [disabled]="descargando()" (click)="descargarPdf()">
          Descargar PDF
        </button>
        </div>
        @if (errorPdf(); as e) {
          <p role="alert" class="aviso aviso--error">{{ e }}</p>
        }
      }

      <dialog #dialogo aria-labelledby="titulo-emitir">
        <form method="dialog" (submit)="$event.preventDefault()">
          <h3 id="titulo-emitir" nxHeadline="subsection-small">Emitir póliza</h3>
          <nx-formfield label="Fecha de inicio">
          <input
            nxInput
            id="fecha-inicio"
            type="date"
            [min]="minimo()"
            [max]="maximo()"
            [value]="fechaInicio()"
            (input)="fechaInicio.set($any($event.target).value)"
          />
          </nx-formfield>
          @if (!fechaValida()) {
            <p role="alert" class="aviso aviso--error">La fecha de inicio debe estar entre hoy y los próximos 30 días</p>
          }
          @if (errorEmision(); as e) {
            <p role="alert" class="aviso aviso--error">{{ e }}</p>
          }
          <div class="acciones">
          <button nxButton="primary" type="button" id="confirmar-emision" [disabled]="emitiendo() || !fechaValida()" (click)="confirmar()">
            Confirmar
          </button>
          <button nxButton="secondary" type="button" id="cancelar-emision" (click)="cerrarDialogo()">Cancelar</button>
          </div>
        </form>
      </dialog>
    </main>
  `,
})
export class Detalle {
  // El mensaje llega por el estado de la navegación (no se repite al recargar).
  protected readonly mensaje: string | undefined =
    inject(Router).getCurrentNavigation()?.extras.state?.['mensaje'];
  protected readonly cotizacion = signal<Cotizacion | null>(null);
  protected readonly error = signal<string | null>(null);

  private readonly router = inject(Router);
  private readonly servicio = inject(CotizacionService);
  private readonly hoy = inject(HOY);
  private readonly dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  protected readonly minimo = signal(this.hoy());
  protected readonly maximo = computed(() => sumarDias(this.minimo(), 30));
  protected readonly fechaInicio = signal(this.minimo());
  /** CA-FE-39: fecha real AAAA-MM-DD entre hoy y hoy + 30 días (bordes incluidos). */
  protected readonly fechaValida = computed(() => {
    const f = this.fechaInicio();
    return (
      /^\d{4}-\d{2}-\d{2}$/.test(f) && sumarDias(f, 0) === f && f >= this.minimo() && f <= this.maximo()
    );
  });
  protected readonly emitiendo = signal(false);
  protected readonly errorEmision = signal<string | null>(null);
  protected readonly descargando = signal(false);
  protected readonly errorPdf = signal<string | null>(null);

  protected readonly puedeEmitir = computed(() => this.cotizacion()?.estado === 'CALCULATED');
  protected readonly variante = computed(() => variantePill(this.cotizacion()?.estado ?? ''));
  protected readonly estado = computed(() => {
    return etiquetaEstadoCotizacion(this.cotizacion()?.estado ?? '');
  });
  protected readonly cliente = computed(() => nombreCliente(this.cotizacion()!.cliente));
  protected readonly vehiculo = computed(() => descripcionVehiculo(this.cotizacion()!.vehiculo));

  constructor() {
    const id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
    this.servicio.detalle(id).subscribe({
      next: (c) => this.cotizacion.set(c),
      error: (e: HttpErrorResponse) => this.error.set(e.error?.mensaje ?? SIN_SERVIDOR),
    });
  }

  protected fecha(iso: string): string {
    return formatearFecha(iso);
  }

  protected factor(valor: number | null): string {
    return valor === null ? '' : formatearNumero(valor, 2);
  }

  // PD1: siempre disponible; PD3: el error de la API se muestra tal cual.
  protected descargarPdf(): void {
    const c = this.cotizacion();
    if (!c || this.descargando()) return;
    this.descargando.set(true);
    this.errorPdf.set(null);
    this.servicio.descargarPdf(c.id, c.numero).subscribe({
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

  // E4: por defecto hoy; mínimo hoy; máximo hoy + 30 días.
  protected abrirDialogo(): void {
    const hoy = this.hoy();
    this.minimo.set(hoy);
    this.fechaInicio.set(hoy);
    this.errorEmision.set(null);
    this.dialogo().nativeElement.showModal();
  }

  protected cerrarDialogo(): void {
    this.dialogo().nativeElement.close();
  }

  // E2: un solo pedido aunque se pulse dos veces.
  protected confirmar(): void {
    const c = this.cotizacion();
    if (!c || this.emitiendo() || !this.fechaValida()) return;
    this.emitiendo.set(true);
    this.errorEmision.set(null);
    this.servicio.emitir(c.id, this.fechaInicio()).subscribe({
      next: (p) => {
        this.cerrarDialogo();
        this.router.navigate(['/polizas', p.id], {
          state: { mensaje: `Póliza ${p.numero} emitida correctamente` },
        });
      },
      error: (e: HttpErrorResponse) => {
        this.emitiendo.set(false);
        // El mensaje de la API se muestra tal cual (E3).
        this.errorEmision.set(e.error?.mensaje ?? SIN_SERVIDOR);
      },
    });
  }
}
