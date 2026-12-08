import { HttpErrorResponse, HttpResponse } from '@angular/common/http';

export interface ArchivoDescargado {
  blob: Blob;
  nombre: string;
}

/** Nombre del archivo según Content-Disposition (api.md 2); si falta, `respaldo`. */
export function nombreDeArchivo(respuesta: HttpResponse<Blob>, respaldo: string): string {
  const cabecera = respuesta.headers.get('Content-Disposition') ?? '';
  const m = /filename\*?=(?:UTF-8'')?"?([^";]+)"?/i.exec(cabecera);
  return m ? decodeURIComponent(m[1]) : respaldo;
}

export function aArchivo(respuesta: HttpResponse<Blob>, respaldo: string): ArchivoDescargado {
  return { blob: respuesta.body as Blob, nombre: nombreDeArchivo(respuesta, respaldo) };
}

/** Guarda el blob con un enlace temporal <a download>. */
export function guardarArchivo(archivo: ArchivoDescargado): void {
  const url = URL.createObjectURL(archivo.blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = archivo.nombre;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

/** Con responseType 'blob' el error JSON de la API llega como Blob: lo convierte a objeto. */
export async function errorComoJson(e: HttpErrorResponse): Promise<HttpErrorResponse> {
  if (!(e.error instanceof Blob)) return e;
  let cuerpo: unknown = null;
  try {
    cuerpo = JSON.parse(await e.error.text());
  } catch {
    // Sin cuerpo JSON: queda sin mensaje y la pantalla muestra el aviso de conexión.
  }
  return new HttpErrorResponse({
    error: cuerpo,
    headers: e.headers,
    status: e.status,
    statusText: e.statusText,
    url: e.url ?? undefined,
  });
}
