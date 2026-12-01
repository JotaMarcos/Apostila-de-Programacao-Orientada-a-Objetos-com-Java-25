package br.com.rionegro.pedidos.estoque;

/** Posição de estoque de um SKU: quantidade livre e quantidade comprometida com pedidos. */
public record SaldoEstoque(String sku, int disponivel, int reservado) {
}
