package br.com.rionegro.otimizacao.aplicacao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

/** Caso de uso idempotente de registro de paradas (chave natural: id do pedido). */
@ApplicationScoped
public class RecepcaoDePedidos {

    private static final Logger LOG = Logger.getLogger(RecepcaoDePedidos.class);

    private final ParametrosDeRoteirizacao parametros;

    RecepcaoDePedidos(ParametrosDeRoteirizacao parametros) {
        this.parametros = parametros;
    }

    @Transactional
    public void registrar(PedidoConfirmadoMensagem pedido) {
        if (ParadaPendente.findById(pedido.pedidoId()) != null) {
            LOG.infof("Pedido %s já registrado; mensagem duplicada ignorada", pedido.pedidoId());
            return;
        }
        var parada = new ParadaPendente();
        parada.pedidoId = pedido.pedidoId();
        parada.dataEntrega = pedido.confirmadoEm().atZone(parametros.fusoHorario()).toLocalDate();
        parada.bairro = pedido.bairro();
        parada.latitude = pedido.latitude();
        parada.longitude = pedido.longitude();
        parada.volumes = pedido.volumes();
        parada.recebidaEm = pedido.confirmadoEm();
        parada.persist();
        LOG.infof("Parada registrada para o pedido %s (%s)", pedido.pedidoId(), pedido.bairro());
    }
}
