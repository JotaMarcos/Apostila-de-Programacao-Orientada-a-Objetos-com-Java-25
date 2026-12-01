package br.com.rionegro.otimizacao.aplicacao;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Parada recebida e ainda não roteirizada (padrão Active Record do Panache). */
@Entity
@Table(name = "parada")
public class ParadaPendente extends PanacheEntityBase {

    @Id
    @Column(name = "pedido_id")
    public UUID pedidoId;

    @Column(name = "data_entrega", nullable = false)
    public LocalDate dataEntrega;

    @Column(nullable = false, length = 80)
    public String bairro;

    @Column(nullable = false)
    public double latitude;

    @Column(nullable = false)
    public double longitude;

    @Column(nullable = false)
    public int volumes;

    @Column(name = "recebida_em", nullable = false)
    public Instant recebidaEm;

    @Column(name = "roteiro_id")
    public UUID roteiroId;

    @Column(name = "ordem")
    public Integer ordem;

    public static List<ParadaPendente> naoRoteirizadas(LocalDate data) {
        return list("dataEntrega = ?1 and roteiroId is null order by recebidaEm", data);
    }
}
