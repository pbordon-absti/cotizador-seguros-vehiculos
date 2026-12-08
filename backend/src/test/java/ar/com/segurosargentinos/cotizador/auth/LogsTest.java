package ar.com.segurosargentinos.cotizador.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import ar.com.segurosargentinos.cotizador.testsupport.ApiTest;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.web.servlet.MockMvc;

@ApiTest
@ExtendWith(OutputCaptureExtension.class)
class LogsTest {

    @Autowired
    MockMvc mvc;

    /**
     * CA-SEG-03 (PARCIAL en la etapa 3): solo login exitoso y fallido, mas un pedido autenticado, un token alterado
     * y una ruta inexistente, con logs en TRACE. Se completa en las etapas 5 a 8 con el flujo completo
     * (cliente, calcular, guardar, emitir), sumando 30123456, 30-71234567-1 y Fernández.
     */
    @Test
    void logsContainNoSensitiveData(CapturedOutput output) throws Exception {
        LoggingSystem logging = LoggingSystem.get(getClass().getClassLoader());
        LogLevel previo = logging.getLoggerConfiguration(LoggingSystem.ROOT_LOGGER_NAME).getEffectiveLevel();
        logging.setLogLevel(LoggingSystem.ROOT_LOGGER_NAME, LogLevel.TRACE);
        String token;
        try {
            String body = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                            .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"Demo2026!\"}"))
                    .andReturn().getResponse().getContentAsString();
            token = JsonPath.read(body, "$.token");
            mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                    .content("{\"email\":\"ana.torres@aseguradora.test\",\"password\":\"Demo2026!x\"}"));
            mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                    .content("{\"email\":\"nadie@aseguradora.test\",\"password\":\"Demo2026!\"}"));
            mvc.perform(get("/api/test/protegida").header("Authorization", "Bearer " + token));
            mvc.perform(get("/api/nada").header("Authorization", "Bearer " + token));
            mvc.perform(get("/api/test/protegida").header("Authorization", "Bearer " + token + "x"));
        } finally {
            logging.setLogLevel(LoggingSystem.ROOT_LOGGER_NAME, previo);
        }
        String salida = output.getAll();
        assertThat(salida).as("la captura de logs funciona").isNotBlank();
        for (String prohibido : new String[] {"Demo2026!", token, token.substring(token.lastIndexOf('.') + 1),
            "$2a$", "ana.torres@aseguradora.test", "nadie@aseguradora.test"}) {
            // se listan las lineas ofensoras (recortadas) para poder ubicar al emisor del log
            assertThat(salida.lines().filter(l -> l.contains(prohibido)).map(l -> l.substring(0, Math.min(l.length(), 160)))
                    .toList()).as("lineas de log con un dato sensible").isEmpty();
        }
    }
}
