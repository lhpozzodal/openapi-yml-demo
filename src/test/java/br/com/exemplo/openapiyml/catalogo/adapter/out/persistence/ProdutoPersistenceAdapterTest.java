package br.com.exemplo.openapiyml.catalogo.adapter.out.persistence;

import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.entity.ProdutoEntity;
import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.mapper.ProdutoPersistenceMapperImpl;
import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.repository.ProdutoJpaRepository;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({ProdutoPersistenceAdapter.class, ProdutoPersistenceMapperImpl.class})
class ProdutoPersistenceAdapterTest {

    @Autowired
    private ProdutoPersistenceAdapter adapter;

    @Autowired
    private ProdutoJpaRepository jpaRepository;

    @Test
    void devePersistirEConsultar() {
        Produto salvo = adapter.save(Produto.novo("SKU-1", "Nome", BigDecimal.TEN));

        assertThat(adapter.findById(salvo.getId())).isPresent();
        assertThat(adapter.existsBySku("SKU-1")).isTrue();
        assertThat(adapter.existsBySku("OUTRO")).isFalse();
        assertThat(adapter.findAll()).hasSize(1);
    }

    @Test
    void deveRemover() {
        Produto salvo = adapter.save(Produto.novo("SKU-2", "Nome", BigDecimal.ONE));
        adapter.deleteById(salvo.getId());

        assertThat(adapter.findById(salvo.getId())).isEmpty();
        assertThat(jpaRepository.count()).isZero();
    }

    @Test
    void deveRetornarVazioQuandoIdNaoExiste() {
        assertThat(adapter.findById(UUID.randomUUID())).isEmpty();
        assertThat(adapter.findAll()).isEqualTo(List.of());
    }

    @Test
    void entityDeveExporGetters() {
        Produto produto = Produto.novo("SKU-3", "Nome", BigDecimal.TEN);
        ProdutoEntity entity = new ProdutoPersistenceMapperImpl().toEntity(produto);

        assertThat(entity.getId()).isEqualTo(produto.getId());
        assertThat(entity.getSku()).isEqualTo("SKU-3");
        assertThat(entity.getNome()).isEqualTo("Nome");
        assertThat(entity.getPreco()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(entity.getCriadoEm()).isEqualTo(produto.getCriadoEm());
    }
}
