package com.coworkhub.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Clock;

/**
 * Reloj central de la aplicación.
 * <p>
 * Todo el código de negocio debe inyectar {@link Clock} y usar {@code LocalDateTime.now(clock)}
 * en lugar de {@code LocalDateTime.now()}, de modo que las reglas que dependen del tiempo
 * (anticipación mínima, cancelaciones, consumo mensual) se puedan probar con un reloj fijo.
 */
@Configuration
public class ClockConfig {

    /** Nombre del bean para inyección explícita con {@code @Qualifier(ClockConfig.SYSTEM_CLOCK)}. */
    public static final String SYSTEM_CLOCK = "systemClock";

    @Bean(SYSTEM_CLOCK)
    @Primary
    @Qualifier(SYSTEM_CLOCK)
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}
