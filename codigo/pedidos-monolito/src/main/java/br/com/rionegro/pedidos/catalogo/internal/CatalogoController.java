package br.com.rionegro.pedidos.catalogo.internal;

import br.com.rionegro.pedidos.catalogo.CatalogoService;
import br.com.rionegro.pedidos.catalogo.NovoProduto;
import br.com.rionegro.pedidos.catalogo.ProdutoResumo;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produtos")
class CatalogoController {

    private final CatalogoService catalogo;

    CatalogoController(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping
    List<ProdutoResumo> listar() {
        return catalogo.listarAtivos();
    }

    @PostMapping
    ResponseEntity<ProdutoResumo> cadastrar(@Valid @RequestBody NovoProduto comando) {
        var criado = catalogo.cadastrar(comando);
        return ResponseEntity.created(URI.create("/api/produtos/" + criado.sku())).body(criado);
    }
}
