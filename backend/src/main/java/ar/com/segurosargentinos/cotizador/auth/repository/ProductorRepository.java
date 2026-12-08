package ar.com.segurosargentinos.cotizador.auth.repository;

import ar.com.segurosargentinos.cotizador.auth.domain.Productor;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ProductorRepository {

    private final JdbcClient jdbc;

    public ProductorRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Productor> findByEmail(String email) {
        return jdbc.sql("SELECT id, nombre, password_hash FROM productor WHERE email = :email")
            .param("email", email)
            .query((rs, i) -> new Productor(rs.getLong("id"), rs.getString("nombre"), rs.getString("password_hash")))
            .optional();
    }
}
