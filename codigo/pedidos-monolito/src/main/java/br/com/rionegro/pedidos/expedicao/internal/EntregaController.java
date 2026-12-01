package br.com.rionegro.pedidos.expedicao.internal;

import br.com.rionegro.pedidos.compartilhado.RecursoNaoEncontradoException;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/entregas")
class EntregaController {

    private final EntregaRepository entregas;
    private final Clock relogio;

    EntregaController(EntregaRepository entregas, Clock relogio) {
        this.entregas = entregas;
        this.relogio = relogio;
    }

    record EntregaResposta(UUID pedidoId, UUID roteiroId, int ordem, double distanciaKm,
                           java.time.Instant previsaoChegada, StatusEntrega status) {
        static EntregaResposta de(Entrega e) {
            return new EntregaResposta(e.getPedidoId(), e.getRoteiroId(), e.getOrdem(),
                    e.getDistanciaKm(), e.getPrevisaoChegada(), e.getStatus());
        }
    }

    @GetMapping
    List<EntregaResposta> porRoteiro(@RequestParam UUID roteiroId) {
        return entregas.findByRoteiroIdOrderByOrdem(roteiroId).stream().map(EntregaResposta::de).toList();
    }

    @PostMapping("/{pedidoId}/conclusao")
    @Transactional
    EntregaResposta concluir(@PathVariable UUID pedidoId) {
        var entrega = entregas.findById(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Entrega do pedido", pedidoId));
        entrega.concluir(relogio);
        return EntregaResposta.de(entregas.save(entrega));
    }
}
