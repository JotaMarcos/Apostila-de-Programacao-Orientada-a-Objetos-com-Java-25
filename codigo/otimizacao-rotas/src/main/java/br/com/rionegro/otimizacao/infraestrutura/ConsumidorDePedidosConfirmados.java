package br.com.rionegro.otimizacao.infraestrutura;

import br.com.rionegro.otimizacao.aplicacao.PedidoConfirmadoMensagem;
import br.com.rionegro.otimizacao.aplicacao.RecepcaoDePedidos;
import io.smallrye.reactive.messaging.annotations.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;

/**
 * Adaptador de entrada (porta de mensageria). Converte explicitamente o corpo
 * JSON no contrato publicado, como leitor tolerante: campos desconhecidos são
 * ignorados para permitir a evolução do produtor sem quebrar o consumidor.
 */
@ApplicationScoped
public class ConsumidorDePedidosConfirmados {

    private final RecepcaoDePedidos recepcao;
    private final ObjectReader leitor;

    ConsumidorDePedidosConfirmados(RecepcaoDePedidos recepcao, ObjectMapper mapper) {
        this.recepcao = recepcao;
        this.leitor = mapper.readerFor(PedidoConfirmadoMensagem.class)
                .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    @Incoming("pedidos-confirmados")
    @Blocking
    public void receber(byte[] corpo) {
        recepcao.registrar(converter(corpo));
    }

    PedidoConfirmadoMensagem converter(byte[] corpo) {
        return leitor.readValue(corpo);
    }
}
