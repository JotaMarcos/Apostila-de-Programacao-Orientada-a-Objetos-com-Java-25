package br.com.rionegro.pedidos.expedicao.internal;

import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import br.com.rionegro.pedidos.expedicao.EntregaConcluida;
import br.com.rionegro.pedidos.expedicao.EntregaProgramada;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.AbstractAggregateRoot;

@Entity
@Table(name = "entrega")
public class Entrega extends AbstractAggregateRoot<Entrega> {

    @Id
    @Column(name = "pedido_id")
    private UUID pedidoId;

    @Column(name = "roteiro_id", nullable = false)
    private UUID roteiroId;

    @Column(nullable = false)
    private int ordem;

    @Column(name = "distancia_km", nullable = false)
    private double distanciaKm;

    @Column(name = "previsao_chegada", nullable = false)
    private Instant previsaoChegada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusEntrega status;

    @Column(name = "concluida_em")
    private Instant concluidaEm;

    @Version
    private long versao;

    protected Entrega() {
    }

    static Entrega programar(RotaPlanejadaMensagem rota) {
        var entrega = new Entrega();
        entrega.pedidoId = rota.pedidoId();
        entrega.roteiroId = rota.roteiroId();
        entrega.ordem = rota.ordem();
        entrega.distanciaKm = rota.distanciaAcumuladaKm();
        entrega.previsaoChegada = rota.previsaoChegada();
        entrega.status = StatusEntrega.PROGRAMADA;
        entrega.registerEvent(new EntregaProgramada(rota.pedidoId(), rota.roteiroId(),
                rota.ordem(), rota.previsaoChegada()));
        return entrega;
    }

    void concluir(Clock relogio) {
        if (status != StatusEntrega.PROGRAMADA) {
            throw new RegraDeNegocioException("ENTREGA_JA_CONCLUIDA", "A entrega já foi concluída");
        }
        status = StatusEntrega.CONCLUIDA;
        concluidaEm = relogio.instant();
        registerEvent(new EntregaConcluida(pedidoId, concluidaEm));
    }

    public UUID getPedidoId() { return pedidoId; }
    public UUID getRoteiroId() { return roteiroId; }
    public int getOrdem() { return ordem; }
    public double getDistanciaKm() { return distanciaKm; }
    public Instant getPrevisaoChegada() { return previsaoChegada; }
    public StatusEntrega getStatus() { return status; }
    public Instant getConcluidaEm() { return concluidaEm; }
}
