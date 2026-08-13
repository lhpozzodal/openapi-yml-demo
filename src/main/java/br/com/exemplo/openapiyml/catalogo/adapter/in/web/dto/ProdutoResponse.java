package br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProdutoResponse(
        UUID id,
        String sku,
        String nome,
        BigDecimal preco,
        Instant criadoEm
) {
}
