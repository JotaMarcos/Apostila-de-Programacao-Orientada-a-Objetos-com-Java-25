package br.com.rionegro.otimizacao.aplicacao;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Teste de componente com PostgreSQL e RabbitMQ provisionados pelo Dev Services. */
@QuarkusTest
class RoteiroResourceTest {

    @Inject RecepcaoDePedidos recepcao;

    private UUID receber(String bairro, double lat, double lon, Instant quando) {
        var id = UUID.randomUUID();
        recepcao.registrar(new PedidoConfirmadoMensagem(id, "12345678000190", bairro, lat, lon, 3,
                new BigDecimal("90.00"), quando));
        return id;
    }

    @Test
    void planeja_roteiro_em_ordem_de_proximidade_e_permite_consulta() {
        var dia = Instant.parse("2026-11-30T15:00:00Z"); // 11h em Manaus
        var longe = receber("Ponta Negra", -3.0647, -60.1028, dia);
        var perto = receber("Distrito Industrial", -3.1150, -59.9800, dia);
        var meio = receber("Centro", -3.1303, -60.0234, dia);

        var local = given().queryParam("data", "2026-11-30")
                .when().post("/api/roteiros")
                .then().statusCode(201)
                .body("paradas", equalTo(3))
                .body("sequencia.pedidoId", contains(perto.toString(), meio.toString(), longe.toString()))
                .extract().header("Location");

        given().when().get(local).then().statusCode(200).body("sequencia", hasSize(3));
    }

    @Test
    void mensagem_duplicada_nao_gera_parada_repetida() {
        var dia = Instant.parse("2026-12-02T14:00:00Z");
        var id = receber("Flores", -3.07, -60.02, dia);
        recepcao.registrar(new PedidoConfirmadoMensagem(id, "12345678000190", "Flores", -3.07, -60.02, 3,
                new BigDecimal("90.00"), dia));

        given().queryParam("data", "2026-12-02").when().post("/api/roteiros")
                .then().statusCode(201).body("paradas", equalTo(1));
    }

    @Test
    void dia_sem_paradas_responde_204() {
        given().queryParam("data", "2030-01-01").when().post("/api/roteiros").then().statusCode(204);
    }
}
