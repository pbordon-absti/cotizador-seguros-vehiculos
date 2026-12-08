import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { NxButtonModule } from '@allianz/ng-aquila/button';
import { NxFormfieldModule } from '@allianz/ng-aquila/formfield';
import { NxHeadlineModule } from '@allianz/ng-aquila/headline';
import { NxInputModule } from '@allianz/ng-aquila/input';
import { NxTableModule } from '@allianz/ng-aquila/table';
import { merge, Observable, Subscription } from 'rxjs';
import {
  CatalogoService,
  ItemCatalogo,
  Plan,
  TipoVehiculo,
  Uso,
} from '../../../core/api/catalogo.service';
import {
  CotizacionService,
  PedidoComparacion,
  PedidoCotizacion,
  PrecioPlan,
  ResultadoCalculo,
} from '../../../core/api/cotizacion.service';
import { Valuacion, ValuacionService } from '../../../core/api/valuacion.service';
import { formatearNumero, formatearPesos, PesosPipe } from '../../../shared/importes';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Cliente, ClienteService, TipoDocumento } from '../../../core/api/cliente.service';

@Component({
  selector: 'app-nueva',
  imports: [
    ReactiveFormsModule,
    DatePipe,
    PesosPipe,
    NxButtonModule,
    NxFormfieldModule,
    NxHeadlineModule,
    NxInputModule,
    NxTableModule,
  ],
  templateUrl: './nueva.html',
  styleUrl: './nueva.css',
})
export class Nueva {
  private readonly clientes = inject(ClienteService);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    tipoDocumento: ['DNI' as TipoDocumento, Validators.required],
    numero: ['', Validators.required],
  });
  protected readonly cliente = signal<Cliente | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly buscando = signal(false);

  // Bloque 2: Vehículo (V3, V4, V5). Los valores de los selects son texto.
  private readonly catalogo = inject(CatalogoService);
  private static readonly MSJ_SIN_RESPUESTA =
    'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.';
  protected readonly tipos: { valor: TipoVehiculo; etiqueta: string }[] = [
    { valor: 'AUTO', etiqueta: 'Auto' },
    { valor: 'MOTO', etiqueta: 'Moto' },
    { valor: 'CAMIONETA', etiqueta: 'Camioneta' },
    { valor: 'CAMION', etiqueta: 'Camión' },
  ];
  // V3: del 2010 al año actual, con el reloj del navegador.
  protected readonly anios: number[] = (() => {
    const actual = new Date().getFullYear();
    const lista: number[] = [];
    for (let a = 2010; a <= actual; a++) lista.push(a);
    return lista;
  })();
  protected readonly vehiculo = inject(FormBuilder).nonNullable.group({
    tipo: ['', Validators.required],
    anio: ['', Validators.required],
    marca: ['', Validators.required],
    modelo: ['', Validators.required],
    version: ['', Validators.required],
    uso: ['', Validators.required],
    patente: ['', [Validators.required, Validators.pattern(/^[A-Z]{3}[0-9]{3}$/)]],
  });
  protected readonly marcas = signal<ItemCatalogo[]>([]);
  protected readonly modelos = signal<ItemCatalogo[]>([]);
  protected readonly versiones = signal<ItemCatalogo[]>([]);
  protected readonly usos = signal<Uso[]>([]);
  protected readonly errorVehiculo = signal<string | null>(null);
  private readonly cargas: Record<string, Subscription | undefined> = {};

  constructor() {
    const c = this.vehiculo.controls;
    // V4: al cambiar un campo se vacían solo sus dependientes; la patente nunca.
    c.tipo.valueChanges.subscribe(() => {
      this.vaciar(['marca', 'modelo', 'version', 'uso']);
      this.cargarMarcas();
      this.cargarUsos();
    });
    c.anio.valueChanges.subscribe(() => {
      this.vaciar(['marca', 'modelo', 'version']);
      this.cargarMarcas();
    });
    c.marca.valueChanges.subscribe(() => {
      this.vaciar(['modelo', 'version']);
      this.cargarModelos();
    });
    c.modelo.valueChanges.subscribe(() => {
      this.vaciar(['version']);
      this.cargarVersiones();
    });
    this.inicializarBloque3();
  }

  // Bloque 3: plan y suma (S3, S5). Cotizar y Guardar (Q1, Manual 7.1).
  private readonly valuaciones = inject(ValuacionService);
  private readonly cotizaciones = inject(CotizacionService);
  private readonly router = inject(Router);
  protected readonly datosPlan = inject(FormBuilder).group({
    plan: ['', Validators.required],
    suma: [null as number | null, Validators.required],
  });
  protected readonly planes = signal<Plan[]>([]);
  protected readonly valuacion = signal<Valuacion | null>(null);
  protected readonly resultado = signal<ResultadoCalculo | null>(null);
  protected readonly errorBloque3 = signal<string | null>(null);
  protected readonly errorCotizar = signal<string | null>(null);
  protected readonly cotizando = signal(false);
  protected readonly guardando = signal(false);
  // Avisa a los computed que algún formulario cambió (los controles no son signals).
  private readonly cambios = signal(0);
  private calculo: Subscription | undefined;

  /** S5: mensaje solo si hay valor y está fuera del rango (el servidor lo repite). */
  protected readonly errorSuma = computed(() => {
    this.cambios();
    const v = this.valuacion();
    const suma = this.datosPlan.controls.suma.value;
    if (!v || suma === null || (suma >= v.minima && suma <= v.maxima)) return null;
    return `La suma asegurada debe estar entre ${formatearPesos(v.minima, 0)} y ${formatearPesos(v.maxima, 0)}`;
  });

  protected readonly puedeCotizar = computed(() => {
    this.cambios();
    return (
      !!this.cliente() &&
      this.vehiculo.valid &&
      this.datosPlan.valid &&
      !!this.valuacion() &&
      !this.errorSuma() &&
      !this.cotizando()
    );
  });

  private inicializarBloque3(): void {
    this.catalogo.planes().subscribe({
      next: (p) => this.planes.set(p),
      error: (e: HttpErrorResponse) => this.errorBloque3.set(this.mensajeDe(e)),
    });
    this.vehiculo.controls.version.valueChanges.subscribe(() => this.cargarValuacion());
    // Q1: cualquier cambio, en cualquier bloque, borra el resultado.
    merge(this.form.valueChanges, this.vehiculo.valueChanges, this.datosPlan.valueChanges).subscribe(
      () => {
        this.invalidar();
        this.cambios.update((n) => n + 1);
        this.actualizarComparacion();
      },
    );
  }

  private mensajeDe(e: HttpErrorResponse): string {
    // Mensaje de la API, sin reescribirlo.
    return e.error?.mensaje ?? Nueva.MSJ_SIN_RESPUESTA;
  }

  /** P4, P5: una fila por cobertura y una celda por plan, en el orden que manda la API. */
  protected readonly filas = computed(() => {
    const planes = this.planes();
    const base = planes[0]?.coberturas ?? [];
    return base.map((c) => ({
      codigo: c.codigo,
      nombre: c.nombre,
      descripcion: c.descripcion,
      celdas: planes.map(
        (p) => (p.coberturas ?? []).find((x) => x.codigo === c.codigo)?.incluida ?? false,
      ),
    }));
  });

  /** P6: total mensual por plan, tal como lo devuelve comparar. Nunca se calcula acá. */
  protected readonly precios = signal<Record<string, PrecioPlan> | null>(null);
  private hayErrorComparar = false;
  private comparacion: Subscription | undefined;
  private clavePedida: string | null = null;

  /** Borra solo el error que vino de comparar, no el de la valuación. */
  private limpiarErrorComparar(): void {
    if (!this.hayErrorComparar) return;
    this.hayErrorComparar = false;
    this.errorBloque3.set(null);
  }

  /** P6: pide los precios solo con cliente, vehículo y suma completos y válidos. */
  private actualizarComparacion(): void {
    const v = this.valuacion();
    const suma = this.datosPlan.controls.suma.value;
    const completo =
      !!this.cliente() && this.vehiculo.valid && !!v && suma !== null && !this.errorSuma();
    if (!completo) {
      this.comparacion?.unsubscribe();
      this.clavePedida = null;
      this.precios.set(null);
      return;
    }
    const pedido = this.pedidoSinPlan();
    const clave = JSON.stringify(pedido);
    if (clave === this.clavePedida) return; // elegir plan no cambia los precios
    this.comparacion?.unsubscribe();
    this.clavePedida = clave;
    this.precios.set(null);
    this.limpiarErrorComparar();
    this.comparacion = this.cotizaciones.comparar(pedido).subscribe({
      next: (r) => {
        this.limpiarErrorComparar();
        const mapa: Record<string, PrecioPlan> = {};
        for (const p of r.planes) mapa[p.plan.codigo] = p;
        this.precios.set(mapa);
      },
      error: (e: HttpErrorResponse) => {
        this.clavePedida = null;
        this.hayErrorComparar = true;
        this.errorBloque3.set(this.mensajeDe(e));
      },
    });
  }

  private invalidar(): void {
    this.calculo?.unsubscribe();
    this.cotizando.set(false);
    this.resultado.set(null);
    this.errorCotizar.set(null);
  }

  /** V4: cambiar la versión recarga el rango y la suma sugerida. */
  private reiniciarValuacion(): void {
    this.cargas['valuacion']?.unsubscribe();
    this.valuacion.set(null);
    this.errorBloque3.set(null);
    this.datosPlan.controls.suma.setValue(null);
  }

  private cargarValuacion(): void {
    this.reiniciarValuacion();
    const { version, anio } = this.vehiculo.getRawValue();
    if (!version || !anio) return;
    this.cargas['valuacion'] = this.valuaciones.obtener(Number(version), Number(anio)).subscribe({
      next: (v) => {
        this.valuacion.set(v);
        this.datosPlan.controls.suma.setValue(v.sugerida);
      },
      error: (e: HttpErrorResponse) => this.errorBloque3.set(this.mensajeDe(e)),
    });
  }

  private pedidoSinPlan(): PedidoComparacion {
    const c = this.cliente()!;
    const v = this.vehiculo.getRawValue();
    const p = this.datosPlan.getRawValue();
    return {
      tipoDocumento: c.tipoDocumento,
      numeroDocumento: c.numeroDocumento,
      tipoVehiculo: v.tipo as TipoVehiculo,
      anioFabricacion: Number(v.anio),
      versionId: Number(v.version),
      tipoUso: v.uso,
      patente: v.patente,
      sumaAsegurada: p.suma ?? 0,
    };
  }

  private pedido(): PedidoCotizacion {
    return { ...this.pedidoSinPlan(), plan: this.datosPlan.getRawValue().plan ?? '' };
  }

  protected cotizar(): void {
    if (!this.puedeCotizar()) return;
    this.errorCotizar.set(null);
    this.cotizando.set(true);
    this.calculo = this.cotizaciones.calcular(this.pedido()).subscribe({
      next: (r) => {
        this.cotizando.set(false);
        this.resultado.set(r);
      },
      error: (e: HttpErrorResponse) => {
        this.cotizando.set(false);
        this.errorCotizar.set(this.mensajeDe(e));
      },
    });
  }

  protected guardar(): void {
    if (!this.resultado() || this.guardando()) return;
    this.errorCotizar.set(null);
    this.guardando.set(true);
    this.cotizaciones.guardar(this.pedido()).subscribe({
      next: (g) =>
        // Q1: el detalle muestra "Cotización [número] guardada" (Manual 9).
        this.router.navigate(['/cotizaciones', g.id], {
          state: { mensaje: `Cotización ${g.numero} guardada` },
        }),
      error: (e: HttpErrorResponse) => {
        this.guardando.set(false);
        this.errorCotizar.set(this.mensajeDe(e));
      },
    });
  }

  protected factor(valor: number | null): string {
    return valor === null ? '' : formatearNumero(valor, 2);
  }

  protected mayusculas(): void {
    const c = this.vehiculo.controls.patente;
    c.setValue(c.value.toUpperCase());
  }

  protected visible(nombre: keyof typeof this.vehiculo.controls, error: string): boolean {
    const c = this.vehiculo.controls[nombre];
    return c.touched && c.hasError(error);
  }

  private vaciar(campos: ('marca' | 'modelo' | 'version' | 'uso')[]): void {
    const listas = {
      marca: ['marcas', this.marcas],
      modelo: ['modelos', this.modelos],
      version: ['versiones', this.versiones],
      uso: ['usos', this.usos],
    } as const;
    for (const f of campos) {
      this.vehiculo.controls[f].setValue('', { emitEvent: false });
      const [clave, lista] = listas[f];
      this.cargas[clave]?.unsubscribe();
      (lista as { set(v: never[]): void }).set([]);
    }
    // V4: sin versión no hay rango ni suma.
    if (campos.includes('version')) this.reiniciarValuacion();
  }

  private cargarMarcas(): void {
    const { tipo, anio } = this.vehiculo.getRawValue();
    if (!tipo || !anio) return;
    this.cargar('marcas', this.catalogo.marcas(tipo, Number(anio)), this.marcas);
  }

  private cargarModelos(): void {
    const { tipo, anio, marca } = this.vehiculo.getRawValue();
    if (!tipo || !anio || !marca) return;
    this.cargar('modelos', this.catalogo.modelos(tipo, Number(anio), Number(marca)), this.modelos);
  }

  private cargarVersiones(): void {
    const { modelo } = this.vehiculo.getRawValue();
    if (!modelo) return;
    this.cargar('versiones', this.catalogo.versiones(Number(modelo)), this.versiones);
  }

  private cargarUsos(): void {
    const { tipo } = this.vehiculo.getRawValue();
    if (!tipo) return;
    this.cargar('usos', this.catalogo.usos(tipo), this.usos);
  }

  private cargar<T>(clave: string, origen: Observable<T[]>, destino: { set(v: T[]): void }): void {
    this.cargas[clave]?.unsubscribe();
    this.errorVehiculo.set(null);
    this.cargas[clave] = origen.subscribe({
      next: (l) => destino.set(l),
      error: (e: HttpErrorResponse) =>
        // Mensaje de la API, sin reescribirlo.
        this.errorVehiculo.set(e.error?.mensaje ?? Nueva.MSJ_SIN_RESPUESTA),
    });
  }

  protected buscar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    // C1: al buscar de nuevo se limpian datos y error previos.
    this.cliente.set(null);
    this.invalidar();
    this.actualizarComparacion();
    this.error.set(null);
    this.buscando.set(true);
    const { tipoDocumento, numero } = this.form.getRawValue();
    this.clientes.buscar(tipoDocumento, numero.trim()).subscribe({
      next: (c) => {
        this.buscando.set(false);
        this.cliente.set(c);
        this.actualizarComparacion();
      },
      error: (e: HttpErrorResponse) => {
        this.buscando.set(false);
        // Mensaje de la API, sin reescribirlo.
        this.error.set(
          e.error?.mensaje ??
            'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.',
        );
      },
    });
  }
}
