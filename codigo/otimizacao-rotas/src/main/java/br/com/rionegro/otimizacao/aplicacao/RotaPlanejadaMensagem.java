package br.com.rionegro.otimizacao.aplicacao;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Contrato publicado na exchange fanout rotas.planejadas (uma mensagem por parada). */
public record RotaPlanejadaMensagem(
        UUID roteiroId,
        LocalDate data,
        UUID pedidoId,
        int ordem,
        double distanciaAcumuladaKm,
        Instant previsaoChegada) {
}
