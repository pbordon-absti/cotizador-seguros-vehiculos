import { Pipe, PipeTransform } from '@angular/core';

/** Formato argentino: punto de miles y coma decimal. Solo formatea, no calcula. */
export function formatearNumero(valor: number, decimales = 2): string {
  const [entera, decimal] = valor.toFixed(decimales).split('.');
  const conMiles = entera.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  return decimal ? `${conMiles},${decimal}` : conMiles;
}

/** Pesos argentinos: "$ 46.332,00". */
export function formatearPesos(valor: number, decimales = 2): string {
  return `$ ${formatearNumero(valor, decimales)}`;
}

@Pipe({ name: 'pesos' })
export class PesosPipe implements PipeTransform {
  transform(valor: number | null | undefined, decimales = 2): string {
    return valor === null || valor === undefined ? '' : formatearPesos(valor, decimales);
  }
}
