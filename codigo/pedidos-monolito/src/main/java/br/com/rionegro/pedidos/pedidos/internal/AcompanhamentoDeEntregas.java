package br.com.rionegro.pedidos.pedidos.internal;

import br.com.rionegro.pedidos.expedicao.EntregaConcluida;
import br.com.rionegro.pedidos.expedicao.EntregaProgramada;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Reage a eventos do módulo de expedição. {@link ApplicationModuleListener}
 * executa de forma assíncrona, após o commit da transação de origem e em nova
 * transação; a publicação fica registrada (outbox) até a conclusão.
 */
@Component
class AcompanhamentoDeEntregas {

    private final PedidoRepository pedidos;

    AcompanhamentoDeEntregas(PedidoRepository pedidos) {
        this.pedidos = pedidos;
    }

    @ApplicationModuleListener
    void ao(EntregaProgramada evento) {
        pedidos.findById(evento.pedidoId()).ifPresent(p -> {
            p.programarEntrega(evento.ordem(), evento.previsaoChegada());
            pedidos.save(p);
        });
    }

    @ApplicationModuleListener
    void ao(EntregaConcluida evento) {
        pedidos.findById(evento.pedidoId()).ifPresent(p -> {
            p.concluirEntrega();
            pedidos.save(p);
        });
    }
}
