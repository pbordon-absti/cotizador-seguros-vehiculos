package ar.com.segurosargentinos.cotizador.auth.domain;

/** Productor (usuario del sistema). El hash nunca sale del modulo ni se imprime. */
public record Productor(long id, String nombre, String passwordHash) {

    @Override
    public String toString() {
        return "Productor[id=" + id + "]";
    }
}
