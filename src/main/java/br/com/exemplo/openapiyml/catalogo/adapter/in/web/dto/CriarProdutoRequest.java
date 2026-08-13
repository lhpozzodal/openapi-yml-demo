package br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CriarProdutoRequest(
        @NotBlank @Size(max = 50) String sku,
        @NotBlank @Size(max = 120) String nome,
        @NotNull @DecimalMin("0.0") BigDecimal preco
) {
}
