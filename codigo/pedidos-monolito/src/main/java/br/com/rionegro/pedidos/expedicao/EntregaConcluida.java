package br.com.rionegro.pedidos.expedicao;

import java.time.Instant;
import java.util.UUID;

/** Evento publicado quando o motorista confirma a entrega. */
public record EntregaConcluida(UUID pedidoId, Instant concluidaEm) {
}
