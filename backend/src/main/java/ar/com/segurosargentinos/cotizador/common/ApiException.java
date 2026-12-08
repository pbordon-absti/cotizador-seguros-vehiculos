package ar.com.segurosargentinos.cotizador.common;

import org.springframework.http.HttpStatus;

/** Error de negocio o de entrada con su HTTP, codigo y mensaje del catalogo de api.md (seccion 4). */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final ApiError error;

    public ApiException(HttpStatus status, String codigo, String mensaje, String campo) {
        super(codigo);
        this.status = status;
        this.error = new ApiError(codigo, mensaje, campo);
    }

    public HttpStatus status() {
        return status;
    }

    public ApiError error() {
        return error;
    }
}
