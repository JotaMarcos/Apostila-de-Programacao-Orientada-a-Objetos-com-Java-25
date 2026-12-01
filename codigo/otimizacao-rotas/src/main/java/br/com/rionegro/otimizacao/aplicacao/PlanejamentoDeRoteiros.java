package br.com.rionegro.otimizacao.aplicacao;

import br.com.rionegro.otimizacao.dominio.Coordenada;
import br.com.rionegro.otimizacao.dominio.Otimizador;
import br.com.rionegro.otimizacao.dominio.Parada;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

/** Caso de uso: fecha o lote do dia, otimiza a sequência e publica a rota. */
@ApplicationScoped
public class PlanejamentoDeRoteiros {

    private final ParametrosDeRoteirizacao parametros;
    private final Emitter<RotaPlanejadaMensagem> rotas;
    private final MeterRegistry metricas;
    private final Otimizador otimizador = new Otimizador();
    private final Clock relogio = Clock.systemUTC();

    PlanejamentoDeRoteiros(ParametrosDeRoteirizacao parametros,
                           @Channel("rotas-planejadas") Emitter<RotaPlanejadaMensagem> rotas,
                           MeterRegistry metricas) {
        this.parametros = parametros;
        this.rotas = rotas;
        this.metricas = metricas;
    }

    @Transactional
    public Optional<Roteiro> planejar(LocalDate data) {
        var pendentes = ParadaPendente.naoRoteirizadas(data);
        if (pendentes.isEmpty()) {
            return Optional.empty();
        }
        var porPedido = new HashMap<UUID, ParadaPendente>();
        var paradas = pendentes.stream().map(p -> {
            porPedido.put(p.pedidoId, p);
            return new Parada(p.pedidoId, new Coordenada(p.latitude, p.longitude), p.volumes);
        }).toList();

        var deposito = new Coordenada(parametros.depositoLatitude(), parametros.depositoLongitude());
        var plano = metricas.timer("roteirizacao.otimizacao").record(() -> otimizador.planejar(deposito, paradas));

        var roteiro = new Roteiro();
        roteiro.id = UUID.randomUUID();
        roteiro.dataEntrega = data;
        roteiro.quantidadeParadas = plano.sequencia().size();
        roteiro.distanciaTotalKm = plano.distanciaTotalKm();
        roteiro.criadoEm = relogio.instant();
        roteiro.persist();

        var saida = relogio.instant();
        for (int i = 0; i < plano.sequencia().size(); i++) {
            var parada = porPedido.get(plano.sequencia().get(i).pedidoId());
            double km = plano.distanciaAcumuladaKm().get(i);
            var previsao = saida.plus(tempoDeViagem(km)).plus(parametros.tempoPorParada().multipliedBy(i));
            parada.roteiroId = roteiro.id;
            parada.ordem = i + 1;
            rotas.send(new RotaPlanejadaMensagem(roteiro.id, data, parada.pedidoId, i + 1, km, previsao));
        }
        metricas.counter("roteirizacao.paradas").increment(plano.sequencia().size());
        return Optional.of(roteiro);
    }

    private Duration tempoDeViagem(double km) {
        return Duration.ofSeconds(Math.round(km / parametros.velocidadeMediaKmH() * 3600));
    }
}
