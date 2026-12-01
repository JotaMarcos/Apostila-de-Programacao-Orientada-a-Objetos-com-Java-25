package br.com.rionegro.pedidos.catalogo;

import br.com.rionegro.pedidos.catalogo.internal.Produto;
import br.com.rionegro.pedidos.catalogo.internal.ProdutoRepository;
import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** API pública do módulo de catálogo. Outros módulos dependem apenas desta classe. */
@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final ProdutoRepository produtos;

    CatalogoService(ProdutoRepository produtos) {
        this.produtos = produtos;
    }

    public Optional<ProdutoResumo> buscarAtivoPorSku(String sku) {
        return produtos.findBySkuAndAtivoTrue(sku).map(Produto::paraResumo);
    }

    public List<ProdutoResumo> listarAtivos() {
        return produtos.findByAtivoTrueOrderByNome().stream().map(Produto::paraResumo).toList();
    }

    @Transactional
    public ProdutoResumo cadastrar(NovoProduto comando) {
        if (produtos.existsBySku(comando.sku())) {
            throw new RegraDeNegocioException("SKU_DUPLICADO",
                    "Já existe produto com o SKU " + comando.sku());
        }
        var produto = new Produto(comando.sku(), comando.nome(), comando.unidade(), comando.preco());
        return produtos.save(produto).paraResumo();
    }
}
