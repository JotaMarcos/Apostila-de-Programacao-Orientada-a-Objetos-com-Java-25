package br.com.rionegro.pedidos.pedidos.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rionegro.pedidos.catalogo.CatalogoService;
import br.com.rionegro.pedidos.catalogo.ProdutoResumo;
import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import br.com.rionegro.pedidos.estoque.EstoqueService;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegistroDePedidosTest {

    @Mock PedidoRepository pedidos;
    @Mock CatalogoService catalogo;
    @Mock EstoqueService estoque;

    RegistroDePedidos registro;

    @BeforeEach
    void preparar() {
        registro = new RegistroDePedidos(pedidos, catalogo, estoque, Clock.systemUTC());
    }

    private static NovoPedido comando(String sku, int quantidade) {
        return new NovoPedido("12345678000190",
                new NovoPedido.Endereco("Rua Ramos Ferreira, 10", "Centro", -3.13, -60.02),
                List.of(new NovoPedido.Item(sku, quantidade)));
    }

    @Test
    void usa_o_preco_do_catalogo_e_reserva_o_estoque() {
        when(catalogo.buscarAtivoPorSku("CUPUACU-POLPA-1KG")).thenReturn(Optional.of(
                new ProdutoResumo(UUID.randomUUID(), "CUPUACU-POLPA-1KG", "Polpa", "UN", new BigDecimal("24.50"))));
        when(pedidos.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        var pedido = registro.registrar(comando("CUPUACU-POLPA-1KG", 4));

        assertThat(pedido.getValorTotal()).isEqualByComparingTo("98.00");
        verify(estoque).reservar("CUPUACU-POLPA-1KG", 4);
    }

    @Test
    void falha_rapido_para_produto_inexistente_sem_tocar_no_estoque() {
        when(catalogo.buscarAtivoPorSku("INEXISTENTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> registro.registrar(comando("INEXISTENTE", 1)))
                .isInstanceOf(RegraDeNegocioException.class)
                .extracting("codigo").isEqualTo("PRODUTO_INDISPONIVEL");
        verify(estoque, never()).reservar(anyString(), anyInt());
        verify(pedidos, never()).save(any());
    }
}
