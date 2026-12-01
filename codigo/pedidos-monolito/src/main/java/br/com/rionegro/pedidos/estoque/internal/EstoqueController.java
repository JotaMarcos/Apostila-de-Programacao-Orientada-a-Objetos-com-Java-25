package br.com.rionegro.pedidos.estoque.internal;

import br.com.rionegro.pedidos.estoque.EstoqueService;
import br.com.rionegro.pedidos.estoque.SaldoEstoque;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estoque")
class EstoqueController {

    record Reposicao(@Positive @Max(100_000) int quantidade) {
    }

    private final EstoqueService estoque;

    EstoqueController(EstoqueService estoque) {
        this.estoque = estoque;
    }

    @GetMapping("/{sku}")
    SaldoEstoque consultar(@PathVariable String sku) {
        return estoque.consultar(sku);
    }

    @PostMapping("/{sku}/reposicoes")
    SaldoEstoque repor(@PathVariable String sku, @Valid @RequestBody Reposicao reposicao) {
        return estoque.repor(sku, reposicao.quantidade());
    }
}
