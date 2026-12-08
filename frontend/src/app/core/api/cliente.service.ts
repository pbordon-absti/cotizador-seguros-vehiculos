import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export type TipoDocumento = 'DNI' | 'CUIT';

export interface Cliente {
  id: number;
  tipoDocumento: TipoDocumento;
  numeroDocumento: string;
  nombre: string | null;
  apellido: string | null;
  razonSocial: string | null;
  fechaNacimiento: string | null;
  edad: number | null;
  email: string;
  telefono: string;
  domicilio: string;
  codigoPostal: string;
  localidad: string;
  provincia: string;
  zona: string;
}

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient);

  buscar(tipoDocumento: TipoDocumento, numero: string): Observable<Cliente> {
    const params = new HttpParams().set('tipoDocumento', tipoDocumento).set('numero', numero);
    return this.http.get<Cliente>(`${environment.apiUrl}/api/clientes`, { params });
  }
}
