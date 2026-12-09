import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ArchivoDescargado, aArchivo } from '../../shared/descarga';
import { environment } from '../../../environments/environment';
import { Cliente, TipoDocumento } from './cliente.service';
import { TipoVehiculo } from './catalogo.service';
import type { Poliza } from './poliza.service';

/** Cuerpo de calcular y de guardar (api.md 2). */
export interface PedidoCotizacion {
  tipoDocumento: TipoDocumento;
  numeroDocumento: string;
  tipoVehiculo: TipoVehiculo;
  anioFabricacion: number;
  versionId: number;
  tipoUso: string;
  patente: string;
  plan: string;
  sumaAsegurada: number;
}

/** Cuerpo de comparar: el de calcular sin `plan` (api.md 2). */
export type PedidoComparacion = Omit<PedidoCotizacion, 'plan'>;

export interface PrecioPlan {
  plan: { codigo: string; nombre: string };
  primaMensual: number;
  impuestos: number;
  totalMensual: number;
}

export interface ResultadoComparacion {
  suma: { asegurada: number; sugerida: number; minima: number; maxima: number };
  planes: PrecioPlan[];
}

export interface LineaDesglose {
  concepto: string;
  factor: number | null;
  importe: number;
}

export interface ResultadoCalculo {
  cliente: Cliente;
  vehiculo: {
    tipo: string;
    marca: string;
    modelo: string;
    version: string;
    anioFabricacion: number;
    antiguedad: number;
    patente: string;
    tipoUso: string;
  };
  plan: { codigo: string; nombre: string; tasaMensual: number };
  suma: { asegurada: number; sugerida: number; minima: number; maxima: number };
  desglose: LineaDesglose[];
  primaMensual: number;
  porcentajeImpuesto: number;
  impuestos: number;
  totalMensual: number;
}

export interface Cotizacion extends ResultadoCalculo {
  id: number;
  numero: string;
  estado: string;
  creadaEn: string;
  venceEl: string;
  poliza?: { id: number; numero: string } | null;
}

export interface ResumenCotizacion {
  id: number;
  numero: string;
  creadaEn: string;
  cliente: string;
  vehiculo: { tipo: string; marca: string; modelo: string };
  plan: string;
  totalMensual: number;
  estado: string;
}

export interface PaginaCotizaciones {
  contenido: ResumenCotizacion[];
  page: number;
  size: number;
  totalElementos: number;
  totalPaginas: number;
}

@Injectable({ providedIn: 'root' })
export class CotizacionService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/api/cotizaciones`;

  calcular(pedido: PedidoCotizacion): Observable<ResultadoCalculo> {
    return this.http.post<ResultadoCalculo>(`${this.base}/calcular`, pedido);
  }

  comparar(pedido: PedidoComparacion): Observable<ResultadoComparacion> {
    return this.http.post<ResultadoComparacion>(`${this.base}/comparar`, pedido);
  }

  guardar(pedido: PedidoCotizacion): Observable<Cotizacion> {
    return this.http.post<Cotizacion>(this.base, pedido);
  }

  listar(page: number, size: number): Observable<PaginaCotizaciones> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PaginaCotizaciones>(this.base, { params });
  }

  detalle(id: number): Observable<Cotizacion> {
    return this.http.get<Cotizacion>(`${this.base}/${id}`);
  }

  /** PD1: PDF del detalle, con el nombre del Content-Disposition; si no llega, `<numero>.pdf`. */
  descargarPdf(id: number, numero: string): Observable<ArchivoDescargado> {
    return this.http
      .get(`${this.base}/${id}/pdf`, { responseType: 'blob', observe: 'response' })
      .pipe(map((r) => aArchivo(r, `${numero}.pdf`)));
  }

  /** Emite la póliza; `fechaInicio` va como AAAA-MM-DD (api.md 2). */
  emitir(id: number, fechaInicio: string): Observable<Poliza> {
    return this.http.post<Poliza>(`${this.base}/${id}/poliza`, { fechaInicio });
  }
}
