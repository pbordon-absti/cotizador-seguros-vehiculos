package ar.com.segurosargentinos.cotizador.testsupport;

import ar.com.segurosargentinos.cotizador.common.ClockConfig;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

/** Reloj de pruebas: el test fija el "ahora" (Fixture F-0 y variantes). */
public class MutableClock extends Clock {

    private volatile Instant instant;

    public MutableClock(Instant instant) {
        this.instant = instant;
    }

    public void set(Instant nuevo) {
        this.instant = nuevo;
    }

    @Override
    public ZoneId getZone() {
        return ClockConfig.ZONA;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
