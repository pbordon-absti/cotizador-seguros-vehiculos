package ar.com.segurosargentinos.cotizador.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Todos los errores salen como {codigo, mensaje, campo} (api.md 3). No se registra el contenido del pedido. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ApiError> negocio(ApiException e) {
        return ResponseEntity.status(e.status()).body(e.error());
    }

    /** Api.md 1: cualquier otra ruta (o verbo no previsto) responde 404. */
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class,
        HttpRequestMethodNotSupportedException.class})
    ResponseEntity<ApiError> rutaInexistente(Exception e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ApiError("RUTA_NO_ENCONTRADA", "Recurso no encontrado", null));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> cuerpoIlegible(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
            .body(new ApiError("PARAMETRO_INVALIDO", "El cuerpo del pedido no es un JSON valido", null));
    }
}
