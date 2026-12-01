package br.com.rionegro.otimizacao.aplicacao;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "roteiro")
public class Roteiro extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "data_entrega", nullable = false)
    public LocalDate dataEntrega;

    @Column(name = "quantidade_paradas", nullable = false)
    public int quantidadeParadas;

    @Column(name = "distancia_total_km", nullable = false)
    public double distanciaTotalKm;

    @Column(name = "criado_em", nullable = false)
    public Instant criadoEm;
}
