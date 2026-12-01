package br.com.rionegro.pedidos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Ponto de entrada do monólito modular. Cada subpacote direto deste pacote
 * (catalogo, estoque, pedidos, expedicao) é um módulo de aplicação verificado
 * pelo Spring Modulith.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class PedidosApplication {

    public static void main(String[] args) {
        SpringApplication.run(PedidosApplication.class, args);
    }
}
