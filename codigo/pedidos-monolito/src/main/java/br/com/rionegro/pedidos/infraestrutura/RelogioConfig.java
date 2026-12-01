package br.com.rionegro.pedidos.infraestrutura;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** O tempo é uma dependência: injetar o relógio torna regras temporais testáveis. */
@Configuration
public class RelogioConfig {

    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }
}
