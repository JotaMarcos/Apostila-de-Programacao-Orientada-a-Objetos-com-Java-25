package br.com.rionegro.pedidos.pedidos.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import br.com.rionegro.pedidos.pedidos.PedidoCancelado;
import br.com.rionegro.pedidos.pedidos.PedidoConfirmado;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Agregado Pedido")
class PedidoTest {

    private static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);
    private static final EnderecoEntrega ENDERECO =
            new EnderecoEntrega("Av. Djalma Batista, 1000", "Chapada", -3.0995, -60.0236);

    private static Pedido pedidoPadrao() {
        return Pedido.registrar("12345678000190", ENDERECO, List.of(
                new ItemPedido("ACAI-POLPA-1KG", 3, new BigDecimal("28.90")),
                new ItemPedido("CASTANHA-500G", 2, new BigDecimal("32.00"))), RELOGIO);
    }

    @Test
    void calcula_total_e_volumes_a_partir_dos_itens() {
        var pedido = pedidoPadrao();

        assertThat(pedido.getValorTotal()).isEqualByComparingTo("150.70");
        assertThat(pedido.volumes()).isEqualTo(5);
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.CONFIRMADO);
    }

    @Test
    void registra_evento_de_confirmacao_com_dados_de_entrega() {
        var pedido = pedidoPadrao();

        assertThat(pedido.eventosPendentes()).singleElement()
                .isInstanceOfSatisfying(PedidoConfirmado.class, e -> {
                    assertThat(e.pedidoId()).isEqualTo(pedido.getId());
                    assertThat(e.bairro()).isEqualTo("Chapada");
                    assertThat(e.confirmadoEm()).isEqualTo(RELOGIO.instant());
                });
    }

    @Test
    void rejeita_pedido_sem_itens() {
        assertThatThrownBy(() -> Pedido.registrar("12345678000190", ENDERECO, List.of(), RELOGIO))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("ao menos um item");
    }

    @Nested
    @DisplayName("máquina de estados")
    class Transicoes {

        @Test
        void segue_o_fluxo_confirmado_em_rota_entregue() {
            var pedido = pedidoPadrao();
            pedido.programarEntrega(1, RELOGIO.instant().plusSeconds(3600));
            assertThat(pedido.getStatus()).isEqualTo(StatusPedido.EM_ROTA);

            pedido.concluirEntrega();
            assertThat(pedido.getStatus()).isEqualTo(StatusPedido.ENTREGUE);
        }

        @Test
        void cancela_apenas_pedido_confirmado() {
            var pedido = pedidoPadrao();
            pedido.cancelar(RELOGIO);

            assertThat(pedido.getStatus()).isEqualTo(StatusPedido.CANCELADO);
            assertThat(pedido.eventosPendentes()).last().isInstanceOf(PedidoCancelado.class);
            assertThatThrownBy(() -> pedido.programarEntrega(1, RELOGIO.instant()))
                    .isInstanceOf(RegraDeNegocioException.class)
                    .hasMessageContaining("CANCELADO");
        }

        @Test
        void nao_permite_cancelar_pedido_em_rota() {
            var pedido = pedidoPadrao();
            pedido.programarEntrega(2, RELOGIO.instant());

            assertThatThrownBy(() -> pedido.cancelar(RELOGIO))
                    .isInstanceOf(RegraDeNegocioException.class);
        }
    }
}
