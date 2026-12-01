package br.com.rionegro.pedidos.catalogo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Comando de cadastro de produto, validado na fronteira HTTP. */
public record NovoProduto(
        @NotBlank @Pattern(regexp = "[A-Z0-9-]{3,30}") String sku,
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Size(max = 10) String unidade,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal preco) {
}
