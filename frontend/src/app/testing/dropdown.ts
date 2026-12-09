import { TestBed } from '@angular/core/testing';

/**
 * Ayudas de test para la lista desplegable de Aquila (`nx-dropdown`).
 * El elemento que se clickea es `nx-dropdown#<id>` (role="combobox"); el panel vive en
 * `.cdk-overlay-container` y cada opción es `nx-dropdown-item[role="option"]`.
 */
type Vista = { detectChanges(): void };

const refrescar = (vista: Vista) => {
  vista.detectChanges();
  TestBed.tick();
  vista.detectChanges();
};

const opcionesAbiertas = () =>
  Array.from(document.querySelectorAll<HTMLElement>('.cdk-overlay-container [role="option"]'));

export function abrir(vista: Vista, host: HTMLElement): void {
  host.click();
  refrescar(vista);
}

export function cerrar(vista: Vista): void {
  document.querySelector<HTMLElement>('.cdk-overlay-container .cdk-overlay-backdrop')?.click();
  refrescar(vista);
}

/** Abre la lista, elige la opción por su texto visible y deja la lista cerrada. */
export function elegirOpcion(vista: Vista, host: HTMLElement, texto: string): void {
  abrir(vista, host);
  const opcion = opcionesAbiertas().find((o) => o.textContent?.trim() === texto);
  if (!opcion) {
    throw new Error(`No hay opción "${texto}" en ${host.id}: ${opcionesAbiertas().map((o) => o.textContent?.trim())}`);
  }
  opcion.click();
  refrescar(vista);
}

/** Textos de las opciones de la lista (la abre y la vuelve a cerrar). */
export function textosDeOpciones(vista: Vista, host: HTMLElement): string[] {
  abrir(vista, host);
  const textos = opcionesAbiertas().map((o) => o.textContent?.trim() ?? '');
  cerrar(vista);
  return textos;
}

/** Texto elegido ('' si no hay selección). */
export function seleccion(host: HTMLElement): string {
  if (!host.classList.contains('is-filled')) return '';
  return host.querySelector('.nx-dropdown__rendered')?.textContent?.trim() ?? '';
}

export const estaDeshabilitado = (host: HTMLElement): boolean =>
  host.getAttribute('aria-disabled') === 'true';
