package br.com.exemplo.openapiyml.catalogo.adapter.in.web.mapper;

import br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto.ProdutoResponse;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProdutoWebMapperTest {

    private final ProdutoWebMapper mapper = new ProdutoWebMapperImpl();

    @Test
    void deveMapearParaResponse() {
        Produto produto = Produto.novo("SKU", "Nome", BigDecimal.TEN);
        ProdutoResponse response = mapper.toResponse(produto);

        assertThat(response.id()).isEqualTo(produto.getId());
        assertThat(response.sku()).isEqualTo("SKU");
        assertThat(response.nome()).isEqualTo("Nome");
        assertThat(response.preco()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(response.criadoEm()).isEqualTo(produto.getCriadoEm());
    }
}
