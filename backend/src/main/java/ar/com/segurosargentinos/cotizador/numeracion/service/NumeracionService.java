package ar.com.segurosargentinos.cotizador.numeracion.service;

import ar.com.segurosargentinos.cotizador.numeracion.repository.SecuenciaRepository;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Q7, E9, backend.md 6: COT-AAAA-NNNNNN y POL-AAAA-NNNNNN. El anio sale del Clock; el correlativo reinicia cada
 * anio (la clave de la secuencia incluye el anio). Exige una transaccion en curso (la del guardado o la emision).
 */
@Service
public class NumeracionService {

    private final SecuenciaRepository secuencias;
    private final Clock clock;

    public NumeracionService(SecuenciaRepository secuencias, Clock clock) {
        this.secuencias = secuencias;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String siguienteCotizacion() {
        return siguiente("COT");
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String siguientePoliza() {
        return siguiente("POL");
    }

    private String siguiente(String tipo) {
        int anio = LocalDate.now(clock).getYear();
        int valor = secuencias.siguienteValor(tipo, anio);
        return String.format(java.util.Locale.ROOT, "%s-%d-%06d", tipo, anio, valor);
    }
}
