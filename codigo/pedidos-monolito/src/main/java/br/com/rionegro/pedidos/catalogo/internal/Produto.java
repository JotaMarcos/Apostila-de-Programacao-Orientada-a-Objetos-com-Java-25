package br.com.rionegro.pedidos.catalogo.internal;

import br.com.rionegro.pedidos.catalogo.ProdutoResumo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 30)
    private String sku;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 10)
    private String unidade;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private boolean ativo;

    @Version
    private long versao;

    protected Produto() {
        // exigido pela especificação JPA
    }

    public Produto(String sku, String nome, String unidade, BigDecimal preco) {
        Objects.requireNonNull(preco, "preco");
        if (preco.signum() <= 0) {
            throw new IllegalArgumentException("O preço deve ser positivo");
        }
        this.id = UUID.randomUUID();
        this.sku = Objects.requireNonNull(sku, "sku");
        this.nome = Objects.requireNonNull(nome, "nome");
        this.unidade = Objects.requireNonNull(unidade, "unidade");
        this.preco = preco;
        this.ativo = true;
    }

    public ProdutoResumo paraResumo() {
        return new ProdutoResumo(id, sku, nome, unidade, preco);
    }
}
