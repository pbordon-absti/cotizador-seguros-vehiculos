package ar.com.segurosargentinos.cotizador.auth.web;

import ar.com.segurosargentinos.cotizador.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    /** POST /api/auth/logout (api.md 2, UX8): revoca el token del pedido. */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal Jwt token) {
        auth.logout(token);
    }

    /** POST /api/auth/login (api.md 1). Cuerpo ausente = campos obligatorios vacios. */
    @PostMapping("/login")
    public LoginResponse login(@RequestBody(required = false) LoginRequest pedido) {
        LoginRequest p = pedido == null ? new LoginRequest(null, null) : pedido;
        AuthService.Sesion s = auth.login(p.email(), p.password());
        return new LoginResponse(s.token(), s.expiraEn(), new LoginResponse.ProductorDto(s.nombreProductor()));
    }
}
