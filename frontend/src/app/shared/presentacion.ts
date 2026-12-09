import { Cliente } from '../core/api/cliente.service';
import { ResultadoCalculo } from '../core/api/cotizacion.service';

/** Texto del cliente: razón social o "Nombre Apellido" más documento. Solo formatea. */
export function nombreCliente(c: Cliente): string {
  const nombre = c.razonSocial ?? [c.nombre, c.apellido].filter(Boolean).join(' ');
  return `${nombre} (${c.tipoDocumento} ${c.numeroDocumento})`;
}

/** Texto del vehículo: marca, modelo, versión, año y patente. */
export function descripcionVehiculo(v: ResultadoCalculo['vehiculo']): string {
  return `${v.marca} ${v.modelo} ${v.version} ${v.anioFabricacion} — ${v.patente}`;
}

const ESTADOS_COTIZACION: Record<string, string> = {
  CALCULATED: 'Calculada',
  EXPIRED: 'Vencida',
  EMITTED: 'Emitida',
};

const TIPOS_VEHICULO: Record<string, string> = {
  AUTO: 'Auto',
  MOTO: 'Moto',
  CAMIONETA: 'Camioneta',
  CAMION: 'Camión',
};

/** Etiqueta en español del estado de una cotización; un código desconocido se muestra tal cual. */
export function etiquetaEstadoCotizacion(estado: string): string {
  return ESTADOS_COTIZACION[estado] ?? estado;
}

/** Etiqueta en español del tipo de vehículo; un código desconocido se muestra tal cual. */
export function etiquetaTipoVehiculo(tipo: string): string {
  return TIPOS_VEHICULO[tipo] ?? tipo;
}

/** Variante visual (solo color de la pill) según el código de estado de cotización o póliza. */
export function variantePill(estado: string): 'ok' | 'info' | 'warn' | 'danger' | 'neutro' {
  switch (estado) {
    case 'CALCULATED':
      return 'info';
    case 'EMITTED':
    case 'ACTIVE':
      return 'ok';
    case 'EXPIRED':
      return 'neutro';
    default:
      return 'neutro';
  }
}
