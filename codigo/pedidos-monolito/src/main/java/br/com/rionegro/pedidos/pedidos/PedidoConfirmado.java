package br.com.rionegro.pedidos.pedidos;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.jmolecules.event.annotation.Externalized;

/**
 * Evento de integração publicado quando um pedido é confirmado. Além dos
 * ouvintes internos, é externalizado para a exchange fanout
 * {@code pedidos.confirmados} do RabbitMQ (contrato consumido pelo serviço de
 * otimização de rotas).
 */
@Externalized("pedidos.confirmados")
public record PedidoConfirmado(
        UUID pedidoId,
        String cnpjCliente,
        String bairro,
        double latitude,
        double longitude,
        int volumes,
        BigDecimal valorTotal,
        Instant confirmadoEm) {
}
