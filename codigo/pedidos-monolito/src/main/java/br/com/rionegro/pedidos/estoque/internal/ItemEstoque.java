package br.com.rionegro.pedidos.estoque.internal;

import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import br.com.rionegro.pedidos.estoque.SaldoEstoque;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "item_estoque")
public class ItemEstoque {

    @Id
    @Column(length = 30)
    private String sku;

    @Column(nullable = false)
    private int disponivel;

    @Column(nullable = false)
    private int reservado;

    @Version
    private long versao;

    protected ItemEstoque() {
    }

    public ItemEstoque(String sku) {
        this.sku = sku;
    }

    public void reservar(int quantidade) {
        exigirPositiva(quantidade);
        if (quantidade > disponivel) {
            throw new RegraDeNegocioException("ESTOQUE_INSUFICIENTE",
                    "Saldo insuficiente para o SKU %s: solicitado %d, disponível %d"
                            .formatted(sku, quantidade, disponivel));
        }
        disponivel -= quantidade;
        reservado += quantidade;
    }

    public void liberar(int quantidade) {
        exigirPositiva(quantidade);
        if (quantidade > reservado) {
            throw new IllegalStateException("Liberação maior que a reserva do SKU " + sku);
        }
        reservado -= quantidade;
        disponivel += quantidade;
    }

    public void repor(int quantidade) {
        exigirPositiva(quantidade);
        disponivel += quantidade;
    }

    public SaldoEstoque paraSaldo() {
        return new SaldoEstoque(sku, disponivel, reservado);
    }

    private static void exigirPositiva(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser positiva");
        }
    }
}
