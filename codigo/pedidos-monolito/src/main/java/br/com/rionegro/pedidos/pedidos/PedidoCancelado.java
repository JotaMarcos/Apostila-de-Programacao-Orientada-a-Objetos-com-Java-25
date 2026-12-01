package br.com.rionegro.pedidos.pedidos;

import java.time.Instant;
import java.util.UUID;

/** Evento interno publicado no cancelamento de um pedido. */
public record PedidoCancelado(UUID pedidoId, Instant canceladoEm) {
}
