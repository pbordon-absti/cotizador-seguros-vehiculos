package ar.com.segurosargentinos.cotizador.auth.web;

/** api.md 2: {token, expiraEn, productor:{nombre}}. */
public record LoginResponse(String token, String expiraEn, ProductorDto productor) {

    public record ProductorDto(String nombre) {
    }

    @Override
    public String toString() {
        return "LoginResponse[...]";
    }
}
