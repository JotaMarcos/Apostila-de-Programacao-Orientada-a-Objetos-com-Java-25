package br.com.rionegro.pedidos.infraestrutura;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Propriedades tipadas e validadas na inicialização (falha rápida). */
@Validated
@ConfigurationProperties("rionegro.seguranca")
public record SegurancaPropriedades(
        @NotBlank @Size(min = 32, message = "o segredo HS256 deve ter ao menos 32 caracteres") String jwtSegredo,
        @NotBlank String emissor) {
}
