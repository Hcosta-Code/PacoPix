package com.pacopix.pacopix_app.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public Counter pixTransfersCounter(MeterRegistry meterRegistry) {
        return Counter.builder("pacopix.pix.transfers")
                .description("Número de transferências PIX concluídas")
                .register(meterRegistry);
    }
}
