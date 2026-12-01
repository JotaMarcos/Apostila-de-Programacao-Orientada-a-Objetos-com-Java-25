package br.com.rionegro.pedidos.pedidos.internal;

import br.com.rionegro.pedidos.catalogo.CatalogoService;
import br.com.rionegro.pedidos.compartilhado.RecursoNaoEncontradoException;
import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import br.com.rionegro.pedidos.estoque.EstoqueService;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de aplicação (caso de uso). Orquestra catálogo, estoque e o agregado
 * Pedido dentro de uma única transação local: ou tudo é gravado, ou nada é.
 */
@Service
public class RegistroDePedidos {

    private final PedidoRepository pedidos;
    private final CatalogoService catalogo;
    private final EstoqueService estoque;
    private final Clock relogio;

    RegistroDePedidos(PedidoRepository pedidos, CatalogoService catalogo,
                      EstoqueService estoque, Clock relogio) {
        this.pedidos = pedidos;
        this.catalogo = catalogo;
        this.estoque = estoque;
        this.relogio = relogio;
    }

    @Transactional
    public Pedido registrar(NovoPedido comando) {
        var itens = comando.itens().stream()
                .map(item -> {
                    var produto = catalogo.buscarAtivoPorSku(item.sku())
                            .orElseThrow(() -> new RegraDeNegocioException("PRODUTO_INDISPONIVEL",
                                    "Produto inexistente ou inativo: " + item.sku()));
                    estoque.reservar(item.sku(), item.quantidade());
                    return new ItemPedido(item.sku(), item.quantidade(), produto.preco());
                })
                .toList();
        var e = comando.endereco();
        var endereco = new EnderecoEntrega(e.logradouro(), e.bairro(), e.latitude(), e.longitude());
        return pedidos.save(Pedido.registrar(comando.cnpjCliente(), endereco, itens, relogio));
    }

    @Transactional
    public Pedido cancelar(UUID id) {
        var pedido = buscar(id);
        pedido.cancelar(relogio);
        pedido.getItens().forEach(i -> estoque.liberar(i.sku(), i.quantidade()));
        return pedidos.save(pedido);
    }

    @Transactional(readOnly = true)
    public Pedido buscar(UUID id) {
        return pedidos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }
}
