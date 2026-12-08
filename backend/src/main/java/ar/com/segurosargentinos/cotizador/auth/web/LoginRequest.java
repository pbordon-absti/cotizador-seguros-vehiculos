package ar.com.segurosargentinos.cotizador.auth.web;

/** Pedido de ingreso. No imprime la clave. */
public record LoginRequest(String email, String password) {

    @Override
    public String toString() {
        return "LoginRequest[...]";
    }
}
