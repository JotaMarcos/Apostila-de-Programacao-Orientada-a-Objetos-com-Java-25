package br.com.rionegro.pedidos.expedicao;

import java.time.Instant;
import java.util.UUID;

/** Evento publicado quando a expedição recebe a rota planejada para um pedido. */
public record EntregaProgramada(UUID pedidoId, UUID roteiroId, int ordem, Instant previsaoChegada) {
}
