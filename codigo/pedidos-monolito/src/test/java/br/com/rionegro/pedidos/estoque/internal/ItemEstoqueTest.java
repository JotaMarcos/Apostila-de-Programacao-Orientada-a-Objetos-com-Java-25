package br.com.rionegro.pedidos.estoque.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class ItemEstoqueTest {

    @Test
    void reserva_move_saldo_de_disponivel_para_reservado() {
        var item = new ItemEstoque("TUCUMA-KG");
        item.repor(10);

        item.reservar(4);

        assertThat(item.paraSaldo().disponivel()).isEqualTo(6);
        assertThat(item.paraSaldo().reservado()).isEqualTo(4);
    }

    @Test
    void nao_reserva_acima_do_disponivel() {
        var item = new ItemEstoque("TUCUMA-KG");
        item.repor(3);

        assertThatThrownBy(() -> item.reservar(4))
                .isInstanceOf(RegraDeNegocioException.class)
                .extracting("codigo").isEqualTo("ESTOQUE_INSUFICIENTE");
        assertThat(item.paraSaldo().disponivel()).isEqualTo(3);
    }

    @ParameterizedTest(name = "quantidade {0} é rejeitada")
    @ValueSource(ints = {0, -1, -50})
    void rejeita_quantidades_nao_positivas(int quantidade) {
        var item = new ItemEstoque("TUCUMA-KG");
        assertThatThrownBy(() -> item.repor(quantidade)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void liberacao_devolve_o_saldo_reservado() {
        var item = new ItemEstoque("TUCUMA-KG");
        item.repor(10);
        item.reservar(7);

        item.liberar(7);

        assertThat(item.paraSaldo()).extracting("disponivel", "reservado").containsExactly(10, 0);
    }
}
