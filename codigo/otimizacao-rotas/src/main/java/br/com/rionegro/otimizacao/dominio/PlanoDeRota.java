package br.com.rionegro.otimizacao.dominio;

import java.util.List;

/**
 * Resultado da otimização: sequência de visita e distâncias acumuladas a
 * partir do depósito (índice i corresponde à parada i da sequência).
 */
public record PlanoDeRota(List<Parada> sequencia, List<Double> distanciaAcumuladaKm, double distanciaTotalKm) {

    public PlanoDeRota {
        sequencia = List.copyOf(sequencia);
        distanciaAcumuladaKm = List.copyOf(distanciaAcumuladaKm);
    }
}
