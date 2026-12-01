package br.com.rionegro.pedidos.pedidos.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/** Objeto de valor imutável (record) mapeado como componente embutido. */
@Embeddable
public record EnderecoEntrega(
        @Column(name = "logradouro", nullable = false, length = 160) String logradouro,
        @Column(name = "bairro", nullable = false, length = 80) String bairro,
        @Column(name = "latitude", nullable = false) double latitude,
        @Column(name = "longitude", nullable = false) double longitude) {

    public EnderecoEntrega {
        Objects.requireNonNull(logradouro, "logradouro");
        Objects.requireNonNull(bairro, "bairro");
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Coordenadas geográficas inválidas");
        }
    }
}
