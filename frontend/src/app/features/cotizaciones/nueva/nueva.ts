import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Cliente, ClienteService, TipoDocumento } from '../../../core/api/cliente.service';

@Component({
  selector: 'app-nueva',
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './nueva.html',
  styleUrl: './nueva.css',
})
export class Nueva {
  private readonly clientes = inject(ClienteService);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    tipoDocumento: ['DNI' as TipoDocumento, Validators.required],
    numero: ['', Validators.required],
  });
  protected readonly cliente = signal<Cliente | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly buscando = signal(false);

  protected buscar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    // C1: al buscar de nuevo se limpian datos y error previos.
    this.cliente.set(null);
    this.error.set(null);
    this.buscando.set(true);
    const { tipoDocumento, numero } = this.form.getRawValue();
    this.clientes.buscar(tipoDocumento, numero.trim()).subscribe({
      next: (c) => {
        this.buscando.set(false);
        this.cliente.set(c);
      },
      error: (e: HttpErrorResponse) => {
        this.buscando.set(false);
        // Mensaje de la API, sin reescribirlo.
        this.error.set(
          e.error?.mensaje ??
            'No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes.',
        );
      },
    });
  }
}
