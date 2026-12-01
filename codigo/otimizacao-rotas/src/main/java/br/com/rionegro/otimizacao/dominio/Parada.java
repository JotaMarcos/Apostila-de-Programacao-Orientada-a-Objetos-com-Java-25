package br.com.rionegro.otimizacao.dominio;

import java.util.Objects;
import java.util.UUID;

/** Ponto de entrega a ser visitado. */
public record Parada(UUID pedidoId, Coordenada local, int volumes) {

    public Parada {
        Objects.requireNonNull(pedidoId, "pedidoId");
        Objects.requireNonNull(local, "local");
    }
}
