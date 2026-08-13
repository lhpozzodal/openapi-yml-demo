package br.com.exemplo.openapiyml.catalogo.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProdutoTest {

    @Test
    void deveCriarProdutoNovo() {
        Produto produto = Produto.novo("NB-001", "Notebook", new BigDecimal("10.00"));

        assertThat(produto.getId()).isNotNull();
        assertThat(produto.getSku()).isEqualTo("NB-001");
        assertThat(produto.getNome()).isEqualTo("Notebook");
        assertThat(produto.getPreco()).isEqualByComparingTo("10.00");
        assertThat(produto.getCriadoEm()).isNotNull();
    }

    @Test
    void deveAtualizarNomeEPreco() {
        Produto produto = Produto.novo("NB-001", "Notebook", new BigDecimal("10.00"));
        produto.atualizar("Ultrabook", new BigDecimal("20.00"));

        assertThat(produto.getNome()).isEqualTo("Ultrabook");
        assertThat(produto.getPreco()).isEqualByComparingTo("20.00");
        assertThat(produto.getSku()).isEqualTo("NB-001");
    }

    @Test
    void deveRejeitarSkuInvalido() {
        assertThatThrownBy(() -> Produto.novo(" ", "Notebook", BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SKU");
        assertThatThrownBy(() -> Produto.novo(null, "Notebook", BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Produto.novo("x".repeat(51), "Notebook", BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveRejeitarNomeInvalido() {
        assertThatThrownBy(() -> Produto.novo("SKU", " ", BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Nome");
        assertThatThrownBy(() -> Produto.novo("SKU", null, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Produto.novo("SKU", "n".repeat(121), BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveRejeitarPrecoInvalido() {
        assertThatThrownBy(() -> Produto.novo("SKU", "Nome", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Preço");
        assertThatThrownBy(() -> Produto.novo("SKU", "Nome", new BigDecimal("-0.01")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveRejeitarIdOuCriadoEmNulos() {
        Instant agora = Instant.now();
        assertThatThrownBy(() -> new Produto(null, "SKU", "Nome", BigDecimal.ONE, agora))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Produto(UUID.randomUUID(), "SKU", "Nome", BigDecimal.ONE, null))
                .isInstanceOf(NullPointerException.class);
    }
}
