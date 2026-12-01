package br.com.rionegro.pedidos.pedidos.internal;

import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import br.com.rionegro.pedidos.pedidos.PedidoCancelado;
import br.com.rionegro.pedidos.pedidos.PedidoConfirmado;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.AbstractAggregateRoot;

/**
 * Raiz de agregado do pedido. Toda mudança de estado passa por métodos de
 * domínio que validam invariantes e registram eventos, publicados pelo Spring
 * Data no momento do {@code save}.
 */
@Entity
@Table(name = "pedido")
public class Pedido extends AbstractAggregateRoot<Pedido> {

    @Id
    private UUID id;

    @Column(name = "cnpj_cliente", nullable = false, length = 14)
    private String cnpjCliente;

    @Embedded
    private EnderecoEntrega endereco;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "item_pedido", joinColumns = @JoinColumn(name = "pedido_id"))
    private List<ItemPedido> itens = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPedido status;

    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "ordem_entrega")
    private Integer ordemEntrega;

    @Column(name = "previsao_entrega")
    private Instant previsaoEntrega;

    @Version
    private long versao;

    protected Pedido() {
    }

    private Pedido(String cnpjCliente, EnderecoEntrega endereco, List<ItemPedido> itens, Clock relogio) {
        if (itens.isEmpty()) {
            throw new RegraDeNegocioException("PEDIDO_SEM_ITENS", "O pedido deve ter ao menos um item");
        }
        this.id = UUID.randomUUID();
        this.cnpjCliente = cnpjCliente;
        this.endereco = endereco;
        this.itens = new ArrayList<>(itens);
        this.valorTotal = itens.stream().map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.criadoEm = relogio.instant();
        this.status = StatusPedido.CONFIRMADO;
        registerEvent(new PedidoConfirmado(id, cnpjCliente, endereco.bairro(), endereco.latitude(),
                endereco.longitude(), volumes(), valorTotal, criadoEm));
    }

    /** Fábrica: o pedido nasce confirmado porque o estoque já foi reservado na mesma transação. */
    public static Pedido registrar(String cnpjCliente, EnderecoEntrega endereco,
                                   List<ItemPedido> itens, Clock relogio) {
        return new Pedido(cnpjCliente, endereco, itens, relogio);
    }

    public void programarEntrega(int ordem, Instant previsao) {
        exigirStatus(StatusPedido.CONFIRMADO, "programar a entrega");
        this.ordemEntrega = ordem;
        this.previsaoEntrega = previsao;
        this.status = StatusPedido.EM_ROTA;
    }

    public void concluirEntrega() {
        exigirStatus(StatusPedido.EM_ROTA, "concluir a entrega");
        this.status = StatusPedido.ENTREGUE;
    }

    public void cancelar(Clock relogio) {
        exigirStatus(StatusPedido.CONFIRMADO, "cancelar");
        this.status = StatusPedido.CANCELADO;
        registerEvent(new PedidoCancelado(id, relogio.instant()));
    }

    public int volumes() {
        return itens.stream().mapToInt(ItemPedido::quantidade).sum();
    }

    private void exigirStatus(StatusPedido esperado, String operacao) {
        if (status != esperado) {
            throw new RegraDeNegocioException("TRANSICAO_INVALIDA",
                    "Não é possível %s de um pedido com status %s".formatted(operacao, status));
        }
    }

    Collection<Object> eventosPendentes() {
        return domainEvents();
    }

    public UUID getId() { return id; }
    public String getCnpjCliente() { return cnpjCliente; }
    public EnderecoEntrega getEndereco() { return endereco; }
    public List<ItemPedido> getItens() { return List.copyOf(itens); }
    public StatusPedido getStatus() { return status; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public Instant getCriadoEm() { return criadoEm; }
    public Integer getOrdemEntrega() { return ordemEntrega; }
    public Instant getPrevisaoEntrega() { return previsaoEntrega; }
}
