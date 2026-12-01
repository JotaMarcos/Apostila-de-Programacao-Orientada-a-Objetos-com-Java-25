package br.com.rionegro.pedidos.infraestrutura;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topologia RabbitMQ declarada como código. Exchanges fanout entregam cópia da
 * mensagem a todas as filas ligadas, permitindo novos consumidores sem alterar
 * o publicador. Mensagens que falham após as tentativas vão para a DLQ.
 */
@Configuration
public class MensageriaConfig {

    public static final String EXCHANGE_PEDIDOS_CONFIRMADOS = "pedidos.confirmados";
    public static final String EXCHANGE_ROTAS_PLANEJADAS = "rotas.planejadas";
    static final String EXCHANGE_DLX = "rionegro.dlx";

    @Bean
    FanoutExchange pedidosConfirmados() {
        return new FanoutExchange(EXCHANGE_PEDIDOS_CONFIRMADOS, true, false);
    }

    @Bean
    FanoutExchange rotasPlanejadas() {
        return new FanoutExchange(EXCHANGE_ROTAS_PLANEJADAS, true, false);
    }

    @Bean
    FanoutExchange deadLetterExchange() {
        return new FanoutExchange(EXCHANGE_DLX, true, false);
    }

    @Bean
    Queue filaRotas(@Value("${rionegro.amqp.fila-rotas}") String nome) {
        return QueueBuilder.durable(nome).deadLetterExchange(EXCHANGE_DLX).build();
    }

    @Bean
    Queue filaMensagensMortas() {
        return QueueBuilder.durable("rionegro.dlq").build();
    }

    @Bean
    Binding ligacaoRotas(Queue filaRotas, FanoutExchange rotasPlanejadas) {
        return BindingBuilder.bind(filaRotas).to(rotasPlanejadas);
    }

    @Bean
    Binding ligacaoDlq(Queue filaMensagensMortas, FanoutExchange deadLetterExchange) {
        return BindingBuilder.bind(filaMensagensMortas).to(deadLetterExchange);
    }

    @Bean
    MessageConverter conversorJson() {
        return new JacksonJsonMessageConverter();
    }
}
