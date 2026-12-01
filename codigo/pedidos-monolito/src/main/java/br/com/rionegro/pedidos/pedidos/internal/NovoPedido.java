package br.com.rionegro.pedidos.pedidos.internal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Comando de registro de pedido recebido pela API (DTO de entrada). */
public record NovoPedido(
        @NotBlank @Pattern(regexp = "\\d{14}", message = "deve conter 14 dígitos") String cnpjCliente,
        @NotNull @Valid Endereco endereco,
        @NotEmpty @Size(max = 50) List<@Valid Item> itens) {

    public record Endereco(
            @NotBlank @Size(max = 160) String logradouro,
            @NotBlank @Size(max = 80) String bairro,
            @DecimalMin("-90") @DecimalMax("90") double latitude,
            @DecimalMin("-180") @DecimalMax("180") double longitude) {
    }

    public record Item(@NotBlank String sku, @Positive @Max(10_000) int quantidade) {
    }
}
