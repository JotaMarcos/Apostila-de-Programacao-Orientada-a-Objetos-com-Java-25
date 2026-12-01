package br.com.rionegro.pedidos.estoque;

import br.com.rionegro.pedidos.compartilhado.RecursoNaoEncontradoException;
import br.com.rionegro.pedidos.estoque.internal.ItemEstoque;
import br.com.rionegro.pedidos.estoque.internal.ItemEstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * API pública do módulo de estoque. As operações de reserva participam da
 * transação do chamador (propagação MANDATORY), garantindo atomicidade entre
 * o registro do pedido e a baixa do saldo.
 */
@Service
public class EstoqueService {

    private final ItemEstoqueRepository itens;

    EstoqueService(ItemEstoqueRepository itens) {
        this.itens = itens;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void reservar(String sku, int quantidade) {
        localizarComBloqueio(sku).reservar(quantidade);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void liberar(String sku, int quantidade) {
        localizarComBloqueio(sku).liberar(quantidade);
    }

    @Transactional
    public SaldoEstoque repor(String sku, int quantidade) {
        var item = itens.findBySkuParaAtualizacao(sku)
                .orElseGet(() -> itens.save(new ItemEstoque(sku)));
        item.repor(quantidade);
        return item.paraSaldo();
    }

    @Transactional(readOnly = true)
    public SaldoEstoque consultar(String sku) {
        return itens.findById(sku)
                .map(ItemEstoque::paraSaldo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estoque do SKU", sku));
    }

    private ItemEstoque localizarComBloqueio(String sku) {
        return itens.findBySkuParaAtualizacao(sku)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estoque do SKU", sku));
    }
}
