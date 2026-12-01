package br.com.rionegro.pedidos.catalogo.internal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, UUID> {

    Optional<Produto> findBySkuAndAtivoTrue(String sku);

    List<Produto> findByAtivoTrueOrderByNome();

    boolean existsBySku(String sku);
}
