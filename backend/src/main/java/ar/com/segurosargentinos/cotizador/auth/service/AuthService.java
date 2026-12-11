package ar.com.segurosargentinos.cotizador.auth.service;

import ar.com.segurosargentinos.cotizador.auth.domain.Productor;
import ar.com.segurosargentinos.cotizador.auth.repository.ProductorRepository;
import ar.com.segurosargentinos.cotizador.auth.repository.SesionRevocadaRepository;
import ar.com.segurosargentinos.cotizador.common.ApiException;
import ar.com.segurosargentinos.cotizador.common.ParametroRepository;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Manual 5.1: ingreso. Mismo error ante usuario inexistente y clave incorrecta. Nada de esto se registra en logs. */
@Service
public class AuthService {

    private static final String LOGIN_INVALIDO = "Usuario o contraseña incorrectos";
    private static final String OBLIGATORIO = "Completá este campo";
    private static final int BCRYPT_MAX_BYTES = 72;

    private final ProductorRepository productores;
    private final SesionRevocadaRepository revocadas;
    private final ParametroRepository parametros;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    /** Hash de relleno: el usuario inexistente tarda lo mismo que la clave mala. */
    private final String hashDeRelleno;

    public AuthService(ProductorRepository productores, SesionRevocadaRepository revocadas, ParametroRepository parametros, PasswordEncoder encoder,
                       JwtEncoder jwtEncoder, Clock clock) {
        this.productores = productores;
        this.revocadas = revocadas;
        this.parametros = parametros;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.hashDeRelleno = encoder.encode("relleno");
    }

    public record Sesion(String token, String expiraEn, String nombreProductor) {
        @Override
        public String toString() {
            return "Sesion[...]";
        }
    }

    public Sesion login(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAMPO_OBLIGATORIO", OBLIGATORIO, "email");
        }
        if (password == null || password.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAMPO_OBLIGATORIO", OBLIGATORIO, "password");
        }
        Optional<Productor> productor = productores.findByEmail(email.trim());
        String hash = productor.map(Productor::passwordHash).orElse(hashDeRelleno);
        boolean claveOk = password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES
            && encoder.matches(password, hash);
        if (productor.isEmpty() || !claveOk) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "LOGIN_INVALIDO", LOGIN_INVALIDO, null);
        }
        return emitir(productor.get());
    }

    /** UX8: revoca el token del pedido. Los demas tokens del productor siguen valiendo. */
    public void logout(Jwt token) {
        revocadas.purgarVencidas(clock.instant());
        if (token.getId() != null && token.getExpiresAt() != null) {
            revocadas.revocar(token.getId(), token.getExpiresAt());
        }
    }

    private Sesion emitir(Productor productor) {
        int horas = parametros.getInt("SESION_HORAS");
        Instant emitido = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        Instant vence = emitido.plus(horas, ChronoUnit.HOURS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .id(UUID.randomUUID().toString())
            .subject(String.valueOf(productor.id()))
            .issuedAt(emitido)
            .expiresAt(vence)
            .build();
        String token = jwtEncoder.encode(
            JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        OffsetDateTime expiraEn = OffsetDateTime.ofInstant(vence, clock.getZone());
        return new Sesion(token, expiraEn.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), productor.nombre());
    }
}
