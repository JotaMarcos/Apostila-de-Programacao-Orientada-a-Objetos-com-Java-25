package br.com.rionegro.pedidos.estoque.internal;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ItemEstoqueRepository extends JpaRepository<ItemEstoque, String> {

    /** SELECT ... FOR UPDATE: serializa reservas concorrentes do mesmo SKU. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from ItemEstoque i where i.sku = :sku")
    Optional<ItemEstoque> findBySkuParaAtualizacao(String sku);
}
