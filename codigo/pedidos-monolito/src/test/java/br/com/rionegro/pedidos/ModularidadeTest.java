package br.com.rionegro.pedidos;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/** Testes de arquitetura: falham se um módulo acessar o pacote interno de outro ou criar ciclos. */
class ModularidadeTest {

    private final ApplicationModules modulos = ApplicationModules.of(PedidosApplication.class);

    @Test
    void respeita_as_fronteiras_dos_modulos() {
        modulos.verify();
    }

    @Test
    void gera_documentacao_dos_modulos() {
        new Documenter(modulos).writeModulesAsPlantUml().writeIndividualModulesAsPlantUml();
    }
}
