package br.com.rionegro.pedidos.pedidos.internal;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
class PedidoController {

    private final RegistroDePedidos registro;

    PedidoController(RegistroDePedidos registro) {
        this.registro = registro;
    }

    @PostMapping
    ResponseEntity<PedidoResposta> registrar(@Valid @RequestBody NovoPedido comando) {
        var pedido = registro.registrar(comando);
        return ResponseEntity.created(URI.create("/api/pedidos/" + pedido.getId()))
                .body(PedidoResposta.de(pedido));
    }

    @GetMapping("/{id}")
    PedidoResposta buscar(@PathVariable UUID id) {
        return PedidoResposta.de(registro.buscar(id));
    }

    @PostMapping("/{id}/cancelamento")
    PedidoResposta cancelar(@PathVariable UUID id) {
        return PedidoResposta.de(registro.cancelar(id));
    }
}
