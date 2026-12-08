import { InjectionToken } from '@angular/core';

/** "Hoy" como AAAA-MM-DD en hora de Buenos Aires. Inyectable para poder fijarlo en los tests. */
export const HOY = new InjectionToken<() => string>('HOY', {
  providedIn: 'root',
  factory: () => () => {
    const partes = new Intl.DateTimeFormat('en-CA', {
      timeZone: 'America/Argentina/Buenos_Aires',
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
    }).formatToParts(new Date());
    const p = (tipo: string) => partes.find((x) => x.type === tipo)?.value ?? '';
    return `${p('year')}-${p('month')}-${p('day')}`;
  },
});

/** Suma días a una fecha AAAA-MM-DD sin depender de la zona horaria. */
export function sumarDias(iso: string, dias: number): string {
  const [a, m, d] = iso.split('-').map(Number);
  const f = new Date(Date.UTC(a, m - 1, d + dias));
  const dd = String(f.getUTCDate()).padStart(2, '0');
  const mm = String(f.getUTCMonth() + 1).padStart(2, '0');
  return `${f.getUTCFullYear()}-${mm}-${dd}`;
}

/** AAAA-MM-DD (o fecha-hora ISO) -> dd/MM/aaaa, sin convertir zonas. */
export function formatearFecha(iso: string): string {
  const [a, m, d] = iso.slice(0, 10).split('-');
  return `${d}/${m}/${a}`;
}
