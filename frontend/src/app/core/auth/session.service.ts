import { Injectable, computed, signal } from '@angular/core';

export interface Sesion {
  token: string;
  expiraEn: string;
  productor: { nombre: string };
}

const KEY = 'cotizador.sesion';

/** Sesión del productor. P-1: el token vive en sessionStorage. */
@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly sesion = signal<Sesion | null>(this.restore());

  readonly token = computed(() => this.sesion()?.token ?? null);
  readonly productor = computed(() => this.sesion()?.productor.nombre ?? null);
  readonly isLoggedIn = computed(() => this.sesion() !== null);

  start(sesion: Sesion): void {
    sessionStorage.setItem(KEY, JSON.stringify(sesion));
    this.sesion.set(sesion);
  }

  clear(): void {
    sessionStorage.removeItem(KEY);
    this.sesion.set(null);
  }

  private restore(): Sesion | null {
    const raw = sessionStorage.getItem(KEY);
    if (!raw) return null;
    try {
      const s = JSON.parse(raw) as Sesion;
      // Si expiraEn ya pasó, se descarta (solo comodidad; el servidor manda).
      if (!s.token || !(Date.parse(s.expiraEn) > Date.now())) throw new Error('vencida');
      return s;
    } catch {
      sessionStorage.removeItem(KEY);
      return null;
    }
  }
}
