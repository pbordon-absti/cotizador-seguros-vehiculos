package ar.com.segurosargentinos.cotizador.cliente.repository;

import ar.com.segurosargentinos.cotizador.cliente.domain.Cliente;
import ar.com.segurosargentinos.cotizador.cliente.domain.Ubicacion;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ClienteRepository {

    private final JdbcClient jdbc;

    public ClienteRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Cliente> findByDocumento(String tipo, String numero) {
        return jdbc.sql("""
                SELECT c.id, c.tipo_documento, c.numero_documento, c.nombre, c.apellido, c.razon_social,
                       c.fecha_nacimiento, c.email, c.telefono, c.domicilio, c.codigo_postal,
                       u.localidad, u.provincia, u.zona_codigo
                FROM cliente c JOIN ubicacion u ON u.id = c.ubicacion_id
                WHERE c.tipo_documento = :tipo AND c.numero_documento = :numero
                """)
            .param("tipo", tipo)
            .param("numero", numero)
            .query((rs, i) -> new Cliente(rs.getLong("id"), rs.getString("tipo_documento"),
                rs.getString("numero_documento"), rs.getString("nombre"), rs.getString("apellido"),
                rs.getString("razon_social"), rs.getObject("fecha_nacimiento", LocalDate.class),
                rs.getString("email"), rs.getString("telefono"), rs.getString("domicilio"),
                rs.getString("codigo_postal"),
                new Ubicacion(rs.getString("localidad"), rs.getString("provincia"), rs.getString("zona_codigo"))))
            .optional();
    }
}
