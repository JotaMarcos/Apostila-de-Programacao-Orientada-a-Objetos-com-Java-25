package br.com.rionegro.pedidos.catalogo;

import java.math.BigDecimal;
import java.util.UUID;

/** Visão pública e imutável de um produto do catálogo (API do módulo). */
public record ProdutoResumo(UUID id, String sku, String nome, String unidade, BigDecimal preco) {
}
