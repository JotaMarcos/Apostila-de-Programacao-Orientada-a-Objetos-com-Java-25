package br.com.rionegro.pedidos.expedicao.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consumidor idempotente: a entrega é identificada pelo id do pedido, então
 * uma mensagem reenviada (entrega "at-least-once") não gera duplicidade.
 */
@Component
class RotaPlanejadaListener {

    private static final Logger log = LoggerFactory.getLogger(RotaPlanejadaListener.class);

    private final EntregaRepository entregas;

    RotaPlanejadaListener(EntregaRepository entregas) {
        this.entregas = entregas;
    }

    @RabbitListener(queues = "${rionegro.amqp.fila-rotas}")
    @Transactional
    void receber(RotaPlanejadaMensagem rota) {
        if (entregas.existsById(rota.pedidoId())) {
            log.info("Rota do pedido {} já registrada; mensagem duplicada ignorada", rota.pedidoId());
            return;
        }
        entregas.save(Entrega.programar(rota));
        log.info("Entrega do pedido {} programada na posição {} do roteiro {}",
                rota.pedidoId(), rota.ordem(), rota.roteiroId());
    }
}
