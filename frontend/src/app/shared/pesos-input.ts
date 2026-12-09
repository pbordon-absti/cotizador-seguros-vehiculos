import { Directive, ElementRef, forwardRef, inject } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { formatearPesos } from './importes';

/** Máximo de dígitos aceptados: evita perder precisión en el número. */
const MAX_DIGITOS = 15;

/**
 * Campo de importe entero en pesos: se ve "$ 10.800.000" (es-AR) y el valor del control es el número.
 * Acepta solo dígitos; reformatea mientras se escribe y al salir del campo. No calcula nada.
 */
@Directive({
  selector: 'input[appPesosInput]',
  host: {
    type: 'text',
    inputmode: 'numeric',
    autocomplete: 'off',
    '(input)': 'alEscribir()',
    '(blur)': 'alSalir()',
  },
  providers: [{ provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => PesosInput), multi: true }],
})
export class PesosInput implements ControlValueAccessor {
  private readonly el = inject<ElementRef<HTMLInputElement>>(ElementRef).nativeElement;
  private cambio: (v: number | null) => void = () => {};
  private tocado: () => void = () => {};

  writeValue(v: number | null): void {
    this.el.value = v === null || v === undefined ? '' : formatearPesos(v, 0);
  }

  registerOnChange(fn: (v: number | null) => void): void {
    this.cambio = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.tocado = fn;
  }

  setDisabledState(deshabilitado: boolean): void {
    this.el.disabled = deshabilitado;
  }

  protected alEscribir(): void {
    const crudo = this.el.value;
    const cursor = this.el.selectionStart ?? crudo.length;
    const digitosAntes = crudo.slice(0, cursor).replace(/\D/g, '').length;
    const digitos = crudo.replace(/\D/g, '').slice(0, MAX_DIGITOS);
    const valor = digitos === '' ? null : Number(digitos);
    this.writeValue(valor);
    // Deja el cursor después del mismo dígito que tenía antes de reformatear.
    let pos = 0;
    let vistos = 0;
    while (pos < this.el.value.length && vistos < Math.min(digitosAntes, digitos.length)) {
      if (/\d/.test(this.el.value[pos])) vistos++;
      pos++;
    }
    this.el.setSelectionRange(pos, pos);
    this.cambio(valor);
  }

  protected alSalir(): void {
    this.tocado();
    const digitos = this.el.value.replace(/\D/g, '');
    this.writeValue(digitos === '' ? null : Number(digitos.slice(0, MAX_DIGITOS)));
  }
}
