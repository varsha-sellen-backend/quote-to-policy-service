package dev.varsha.quote.common;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The only place that knows about the system clock. Everything else asks for a {@link Clock}
 * so tests can move time forward (for example to expire a quote).
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
