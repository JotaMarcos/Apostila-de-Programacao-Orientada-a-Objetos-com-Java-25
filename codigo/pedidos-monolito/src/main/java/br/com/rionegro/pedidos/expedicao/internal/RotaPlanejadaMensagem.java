package br.com.rionegro.pedidos.expedicao.internal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Contrato da mensagem publicada pelo serviço de otimização na exchange fanout
 * {@code rotas.planejadas}. Mudanças devem ser retrocompatíveis (apenas
 * acréscimo de campos opcionais).
 */
public record RotaPlanejadaMensagem(
        UUID roteiroId,
        LocalDate data,
        UUID pedidoId,
        int ordem,
        double distanciaAcumuladaKm,
        Instant previsaoChegada) {
}
