package ar.com.segurosargentinos.cotizador.common;

/** Formato de error unico de la API (api.md 3, D-10). {@code campo} es null si el error no es de un campo. */
public record ApiError(String codigo, String mensaje, String campo) {
}
