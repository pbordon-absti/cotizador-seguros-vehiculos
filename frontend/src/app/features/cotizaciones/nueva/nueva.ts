import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';
import {
  CatalogoService,
  ItemCatalogo,
  TipoVehiculo,
  Uso,
} from '../../../core/api/catalogo.service';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Cliente, ClienteService, TipoDocumento } from '../../../core/api/cliente.service';

@Component({
  selector: 'app-nueva',
  imports: [ReactiveFormsModule, DatePipe],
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
    this.error.set(null);
    this.buscando.set(true);
    const { tipoDocumento, numero } = this.form.getRawValue();
    this.clientes.buscar(tipoDocumento, numero.trim()).subscribe({
      next: (c) => {
        this.buscando.set(false);
        this.cliente.set(c);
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
