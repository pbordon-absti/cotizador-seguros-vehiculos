import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface Valuacion {
  valor0km: number;
  antiguedad: number;
  sugerida: number;
  minima: number;
  maxima: number;
}

@Injectable({ providedIn: 'root' })
export class ValuacionService {
  private readonly http = inject(HttpClient);

  obtener(versionId: number, anio: number): Observable<Valuacion> {
    const params = new HttpParams().set('versionId', versionId).set('anio', anio);
    return this.http.get<Valuacion>(`${environment.apiUrl}/api/valuacion`, { params });
  }
}
