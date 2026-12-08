import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ResultadoCalculo } from './cotizacion.service';

/** Póliza (api.md 2): condiciones de su cotización más número, estado y vigencia. */
export interface Poliza {
  id: number;
  numero: string;
  estado: string;
  fechaInicio: string;
  fechaFin: string;
  cotizacion: { id: number; numero: string };
  cliente: ResultadoCalculo['cliente'];
  vehiculo: ResultadoCalculo['vehiculo'];
  plan: ResultadoCalculo['plan'];
  suma: ResultadoCalculo['suma'];
  primaMensual: number;
  impuestos: number;
  totalMensual: number;
}

@Injectable({ providedIn: 'root' })
export class PolizaService {
  private readonly http = inject(HttpClient);

  detalle(id: number): Observable<Poliza> {
    return this.http.get<Poliza>(`${environment.apiUrl}/api/polizas/${id}`);
  }
}
