package br.com.rionegro.pedidos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.rionegro.pedidos.estoque.EstoqueService;
import br.com.rionegro.pedidos.infraestrutura.MensageriaConfig;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import tools.jackson.databind.json.JsonMapper;

/**
 * Teste de integração ponta a ponta com PostgreSQL e RabbitMQ reais em
 * containers: API HTTP, transação, outbox, externalização do evento e consumo
 * da rota planejada.
 */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class FluxoDePedidoIT {

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Container @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-management-alpine");

    private static final String FILA_TESTE = "teste.pedidos-confirmados";
    private static final RequestPostProcessor ESCRITA =
            jwt().authorities(() -> "SCOPE_pedidos:escrita", () -> "SCOPE_pedidos:leitura");

    @Autowired MockMvc mvc;
    @Autowired RabbitTemplate rabbitTemplate;
    @Autowired AmqpAdmin admin;
    @Autowired EstoqueService estoque;
    @Autowired JsonMapper json;

    @BeforeEach
    void ligarFilaDeTeste() {
        var fila = new Queue(FILA_TESTE, true, false, false);
        admin.declareQueue(fila);
        admin.declareBinding(BindingBuilder.bind(fila)
                .to(new FanoutExchange(MensageriaConfig.EXCHANGE_PEDIDOS_CONFIRMADOS)));
        admin.purgeQueue(FILA_TESTE, false);
    }

    @Test
    void pedido_confirmado_e_publicado_roteirizado_e_colocado_em_rota() throws Exception {
        var saldoAntes = estoque.consultar("FARINHA-UARINI-1KG").disponivel();

        var resposta = mvc.perform(post("/api/pedidos").with(ESCRITA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cnpjCliente": "04567890000155",
                                 "endereco": {"logradouro": "Rua Recife, 500", "bairro": "Adrianópolis",
                                              "latitude": -3.1037, "longitude": -60.0154},
                                 "itens": [{"sku": "FARINHA-UARINI-1KG", "quantidade": 10}]}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorTotal").value(199.00))
                .andReturn().getResponse().getContentAsString();
        var pedidoId = UUID.fromString(json.readTree(resposta).get("id").asString());

        // 1. Transação local: estoque reservado junto com o pedido
        assertThat(estoque.consultar("FARINHA-UARINI-1KG").disponivel()).isEqualTo(saldoAntes - 10);

        // 2. Outbox + externalização: o evento chega à exchange fanout
        Map<String, Object> evento = rabbitTemplate.receiveAndConvert(FILA_TESTE, 10_000,
                new ParameterizedTypeReference<>() { });
        assertThat(evento).containsEntry("pedidoId", pedidoId.toString())
                .containsEntry("bairro", "Adrianópolis").containsEntry("volumes", 10);

        // 3. Simula o serviço de otimização publicando a rota planejada
        rabbitTemplate.convertAndSend(MensageriaConfig.EXCHANGE_ROTAS_PLANEJADAS, "",
                Map.of("roteiroId", UUID.randomUUID().toString(), "data", LocalDate.now().toString(),
                        "pedidoId", pedidoId.toString(), "ordem", 1, "distanciaAcumuladaKm", 7.4,
                        "previsaoChegada", Instant.now().plusSeconds(1800).toString()));

        // 4. Consumo assíncrono: expedição programa a entrega e o pedido passa a EM_ROTA
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                mvc.perform(get("/api/pedidos/{id}", pedidoId).with(ESCRITA))
                        .andExpect(jsonPath("$.status").value("EM_ROTA"))
                        .andExpect(jsonPath("$.ordemEntrega").value(1)));
    }

    @Test
    void estoque_insuficiente_responde_422_e_nao_altera_saldo() throws Exception {
        var saldoAntes = estoque.consultar("TUCUMA-KG").disponivel();

        mvc.perform(post("/api/pedidos").with(ESCRITA).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cnpjCliente": "04567890000155",
                                 "endereco": {"logradouro": "Rua A, 1", "bairro": "Centro",
                                              "latitude": -3.13, "longitude": -60.02},
                                 "itens": [{"sku": "ACAI-POLPA-1KG", "quantidade": 1},
                                           {"sku": "TUCUMA-KG", "quantidade": 9999}]}"""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value("ESTOQUE_INSUFICIENTE"));

        // rollback: nem o açaí reservado antes da falha permanece reservado
        assertThat(estoque.consultar("TUCUMA-KG").disponivel()).isEqualTo(saldoAntes);
        assertThat(estoque.consultar("ACAI-POLPA-1KG").reservado()).isZero();
    }
}
