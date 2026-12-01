package br.com.rionegro.otimizacao.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Heurística para o Problema do Caixeiro Viajante com rota aberta a partir do
 * depósito: construção pelo vizinho mais próximo, O(n²), seguida de melhoria
 * local 2-opt até não haver troca que reduza a distância. Classe pura, sem
 * dependência de framework: testável isoladamente e reutilizável.
 */
public final class Otimizador {

    private static final double EPSILON = 1e-9;

    public PlanoDeRota planejar(Coordenada deposito, List<Parada> paradas) {
        if (paradas.isEmpty()) {
            return new PlanoDeRota(List.of(), List.of(), 0);
        }
        var rota = vizinhoMaisProximo(deposito, paradas);
        melhorarCom2Opt(deposito, rota);
        return consolidar(deposito, rota);
    }

    List<Parada> vizinhoMaisProximo(Coordenada deposito, List<Parada> paradas) {
        var restantes = new ArrayList<>(paradas);
        var rota = new ArrayList<Parada>(paradas.size());
        var atual = deposito;
        while (!restantes.isEmpty()) {
            Parada maisProxima = restantes.getFirst();
            for (var candidata : restantes) {
                if (atual.distanciaKm(candidata.local()) < atual.distanciaKm(maisProxima.local())) {
                    maisProxima = candidata;
                }
            }
            restantes.remove(maisProxima);
            rota.add(maisProxima);
            atual = maisProxima.local();
        }
        return rota;
    }

    /** Inverte trechos [i..j] enquanto houver ganho (rota aberta: sem retorno ao depósito). */
    void melhorarCom2Opt(Coordenada deposito, List<Parada> rota) {
        boolean melhorou = true;
        while (melhorou) {
            melhorou = false;
            for (int i = 0; i < rota.size() - 1; i++) {
                for (int j = i + 1; j < rota.size(); j++) {
                    var antes = i == 0 ? deposito : rota.get(i - 1).local();
                    var inicio = rota.get(i).local();
                    var fim = rota.get(j).local();
                    double atual = antes.distanciaKm(inicio);
                    double proposto = antes.distanciaKm(fim);
                    if (j + 1 < rota.size()) {
                        var depois = rota.get(j + 1).local();
                        atual += fim.distanciaKm(depois);
                        proposto += inicio.distanciaKm(depois);
                    }
                    if (proposto + EPSILON < atual) {
                        java.util.Collections.reverse(rota.subList(i, j + 1));
                        melhorou = true;
                    }
                }
            }
        }
    }

    public static double distanciaTotal(Coordenada deposito, List<Parada> rota) {
        double total = 0;
        var atual = deposito;
        for (var p : rota) {
            total += atual.distanciaKm(p.local());
            atual = p.local();
        }
        return total;
    }

    private static PlanoDeRota consolidar(Coordenada deposito, List<Parada> rota) {
        var acumuladas = new ArrayList<Double>(rota.size());
        double total = 0;
        var atual = deposito;
        for (var p : rota) {
            total += atual.distanciaKm(p.local());
            acumuladas.add(total);
            atual = p.local();
        }
        return new PlanoDeRota(rota, acumuladas, total);
    }
}
