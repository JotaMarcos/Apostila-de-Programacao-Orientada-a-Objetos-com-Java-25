package br.com.rionegro.otimizacao.infraestrutura;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.rionegro.otimizacao.aplicacao.PedidoConfirmadoMensagem;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Teste de contrato do consumidor: o exemplo em contratos/ reproduz o corpo
 * real publicado pelo monólito (capturado da fila de mensagens mortas).
 */
@QuarkusTest
class ContratoPedidoConfirmadoTest {

    @Inject ConsumidorDePedidosConfirmados consumidor;

    @Test
    void interpreta_o_contrato_v1_publicado_pelo_monolito() throws Exception {
        byte[] corpo;
        try (var in = getClass().getResourceAsStream("/contratos/pedido-confirmado-v1.json")) {
            corpo = in.readAllBytes();
        }

        PedidoConfirmadoMensagem m = consumidor.converter(corpo);

        assertThat(m.pedidoId()).isEqualTo(UUID.fromString("db280cc3-7f97-421d-9855-c78c30318ae6"));
        assertThat(m.volumes()).isEqualTo(30);
        assertThat(m.valorTotal()).isEqualByComparingTo("597.00");
        assertThat(m.confirmadoEm()).isNotNull();
    }
}
