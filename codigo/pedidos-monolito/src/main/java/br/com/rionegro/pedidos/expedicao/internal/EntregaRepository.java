package br.com.rionegro.pedidos.expedicao.internal;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntregaRepository extends JpaRepository<Entrega, UUID> {

    List<Entrega> findByRoteiroIdOrderByOrdem(UUID roteiroId);
}
