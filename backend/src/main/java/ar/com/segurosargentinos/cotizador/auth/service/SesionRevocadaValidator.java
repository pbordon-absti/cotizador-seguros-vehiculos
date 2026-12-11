package ar.com.segurosargentinos.cotizador.auth.service;

import ar.com.segurosargentinos.cotizador.auth.repository.SesionRevocadaRepository;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** UX8: rechaza el token cuya sesion se cerro. Un token sin jti (anterior al cambio) no se puede revocar. */
@Component
public class SesionRevocadaValidator implements OAuth2TokenValidator<Jwt> {

    private static final OAuth2Error REVOCADO =
        new OAuth2Error("invalid_token", "Sesion cerrada", null);

    private final SesionRevocadaRepository revocadas;

    public SesionRevocadaValidator(SesionRevocadaRepository revocadas) {
        this.revocadas = revocadas;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        String jti = jwt.getId();
        if (jti != null && revocadas.estaRevocada(jti)) {
            return OAuth2TokenValidatorResult.failure(REVOCADO);
        }
        return OAuth2TokenValidatorResult.success();
    }
}
