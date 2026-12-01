package br.com.rionegro.pedidos.pedidos.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Representação de saída: desacopla o contrato HTTP do modelo persistente. */
public record PedidoResposta(
        UUID id,
        String cnpjCliente,
        String bairro,
        StatusPedido status,
        BigDecimal valorTotal,
        Instant criadoEm,
        Integer ordemEntrega,
        Instant previsaoEntrega,
        List<ItemPedido> itens) {

    static PedidoResposta de(Pedido p) {
        return new PedidoResposta(p.getId(), p.getCnpjCliente(), p.getEndereco().bairro(),
                p.getStatus(), p.getValorTotal(), p.getCriadoEm(), p.getOrdemEntrega(),
                p.getPrevisaoEntrega(), p.getItens());
    }
}
