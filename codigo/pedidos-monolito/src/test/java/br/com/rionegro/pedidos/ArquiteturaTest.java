package br.com.rionegro.pedidos;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.web.bind.annotation.RestController;

@AnalyzeClasses(packages = "br.com.rionegro.pedidos", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaTest {

    @ArchTest
    static final ArchRule controladores_ficam_em_pacotes_internos =
            classes().that().areAnnotatedWith(RestController.class)
                    .should().resideInAPackage("..internal..")
                    .andShould().notBePublic();

    @ArchTest
    static final ArchRule dominio_nao_depende_da_web =
            noClasses().that().haveSimpleNameNotEndingWith("Controller")
                    .and().resideInAPackage("br.com.rionegro.pedidos.(*).internal..")
                    .should().dependOnClassesThat().resideInAPackage("org.springframework.web..");

    @ArchTest
    static final ArchRule nucleo_compartilhado_nao_depende_de_modulos =
            noClasses().that().resideInAPackage("..compartilhado..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..catalogo..", "..estoque..", "..pedidos.pedidos..", "..expedicao..");
}
