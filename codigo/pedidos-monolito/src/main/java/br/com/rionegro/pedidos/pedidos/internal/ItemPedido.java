package br.com.rionegro.pedidos.pedidos.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.util.Objects;

/** Item de pedido: preço congelado no momento da compra. */
@Embeddable
public record ItemPedido(
        @Column(name = "sku", nullable = false, length = 30) String sku,
        @Column(name = "quantidade", nullable = false) int quantidade,
        @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
        BigDecimal precoUnitario) {

    public ItemPedido {
        Objects.requireNonNull(sku, "sku");
        Objects.requireNonNull(precoUnitario, "precoUnitario");
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser positiva");
        }
    }

    public BigDecimal subtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
