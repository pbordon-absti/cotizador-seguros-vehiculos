package ar.com.segurosargentinos.cotizador;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CotizadorApplication {

    public static void main(String[] args) {
        // Zona de negocio fija (D-02); evita alias de SO que PostgreSQL rechaza.
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/Argentina/Buenos_Aires"));
        SpringApplication.run(CotizadorApplication.class, args);
    }
}
