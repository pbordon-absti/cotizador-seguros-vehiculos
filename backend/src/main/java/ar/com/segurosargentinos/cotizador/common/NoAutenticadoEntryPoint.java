package ar.com.segurosargentinos.cotizador.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** Token ausente, alterado o vencido: 401 NO_AUTENTICADO con el formato de error (api.md 4, D-11). */
@Component
public class NoAutenticadoEntryPoint implements AuthenticationEntryPoint {

    public static final String MENSAJE = "La sesión venció. Ingresá de nuevo";

    private final ObjectMapper mapper;

    public NoAutenticadoEntryPoint(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        mapper.writeValue(response.getOutputStream(), new ApiError("NO_AUTENTICADO", MENSAJE, null));
    }
}
