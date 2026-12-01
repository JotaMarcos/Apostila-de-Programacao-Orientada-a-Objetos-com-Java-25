package br.com.rionegro.otimizacao.aplicacao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Contrato do evento publicado pelo monólito na exchange fanout pedidos.confirmados. */
public record PedidoConfirmadoMensagem(
        UUID pedidoId,
        String cnpjCliente,
        String bairro,
        double latitude,
        double longitude,
        int volumes,
        BigDecimal valorTotal,
        Instant confirmadoEm) {
}
