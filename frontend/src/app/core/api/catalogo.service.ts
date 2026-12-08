import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export type TipoVehiculo = 'AUTO' | 'MOTO' | 'CAMIONETA' | 'CAMION';

export interface ItemCatalogo {
  id: number;
  nombre: string;
}

export interface Uso {
  codigo: string;
  nombre: string;
}

export interface CoberturaPlan {
  codigo: string;
  nombre: string;
  descripcion: string;
  incluida: boolean;
}

export interface Plan {
  codigo: string;
  nombre: string;
  descripcion: string;
  coberturas: CoberturaPlan[];
}

@Injectable({ providedIn: 'root' })
export class CatalogoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/api/catalogo`;

  marcas(tipo: string, anio: number): Observable<ItemCatalogo[]> {
    const params = new HttpParams().set('tipo', tipo).set('anio', anio);
    return this.http.get<ItemCatalogo[]>(`${this.base}/marcas`, { params });
  }

  modelos(tipo: string, anio: number, marcaId: number): Observable<ItemCatalogo[]> {
    const params = new HttpParams().set('tipo', tipo).set('anio', anio).set('marcaId', marcaId);
    return this.http.get<ItemCatalogo[]>(`${this.base}/modelos`, { params });
  }

  versiones(modeloId: number): Observable<ItemCatalogo[]> {
    const params = new HttpParams().set('modeloId', modeloId);
    return this.http.get<ItemCatalogo[]>(`${this.base}/versiones`, { params });
  }

  usos(tipo: string): Observable<Uso[]> {
    const params = new HttpParams().set('tipo', tipo);
    return this.http.get<Uso[]>(`${this.base}/usos`, { params });
  }

  planes(): Observable<Plan[]> {
    return this.http.get<Plan[]>(`${this.base}/planes`);
  }
}
