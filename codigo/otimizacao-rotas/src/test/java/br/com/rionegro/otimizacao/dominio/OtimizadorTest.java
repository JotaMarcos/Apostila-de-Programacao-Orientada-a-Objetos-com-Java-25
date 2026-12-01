package br.com.rionegro.otimizacao.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

class OtimizadorTest {

    private static final Coordenada DEPOSITO = new Coordenada(-3.1190, -59.9690);
    private final Otimizador otimizador = new Otimizador();

    private static Parada parada(double lat, double lon) {
        return new Parada(UUID.randomUUID(), new Coordenada(lat, lon), 1);
    }

    @Test
    void distancia_haversine_entre_pontos_conhecidos() {
        // Teatro Amazonas -> Ponta Negra: aproximadamente 11 km em linha reta
        var teatro = new Coordenada(-3.1303, -60.0234);
        var pontaNegra = new Coordenada(-3.0647, -60.1028);
        assertThat(teatro.distanciaKm(pontaNegra)).isCloseTo(11.4, within(0.5));
    }

    @Test
    void visita_cada_parada_exatamente_uma_vez() {
        var paradas = List.of(parada(-3.10, -60.02), parada(-3.05, -60.05), parada(-3.13, -60.00));

        var plano = otimizador.planejar(DEPOSITO, paradas);

        assertThat(plano.sequencia()).containsExactlyInAnyOrderElementsOf(paradas);
        assertThat(plano.distanciaAcumuladaKm()).isSorted();
        assertThat(plano.distanciaTotalKm()).isEqualTo(plano.distanciaAcumuladaKm().getLast());
    }

    @Test
    void pontos_colineares_sao_visitados_em_ordem_crescente_de_distancia() {
        var perto = parada(-3.119, -59.99);
        var meio = parada(-3.119, -60.02);
        var longe = parada(-3.119, -60.05);

        var plano = otimizador.planejar(DEPOSITO, List.of(longe, perto, meio));

        assertThat(plano.sequencia()).containsExactly(perto, meio, longe);
    }

    @RepeatedTest(20)
    void dois_opt_nunca_piora_a_solucao_do_vizinho_mais_proximo() {
        var aleatorio = new Random();
        var paradas = new ArrayList<Parada>();
        for (int i = 0; i < 25; i++) {
            paradas.add(parada(-3.15 + aleatorio.nextDouble() * 0.12, -60.10 + aleatorio.nextDouble() * 0.14));
        }
        var construida = otimizador.vizinhoMaisProximo(DEPOSITO, paradas);
        double antes = Otimizador.distanciaTotal(DEPOSITO, construida);

        otimizador.melhorarCom2Opt(DEPOSITO, construida);

        assertThat(Otimizador.distanciaTotal(DEPOSITO, construida)).isLessThanOrEqualTo(antes + 1e-9);
    }

    @Test
    void lista_vazia_gera_plano_vazio() {
        assertThat(otimizador.planejar(DEPOSITO, List.of()).sequencia()).isEmpty();
    }
}
