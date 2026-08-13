package br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.mapper;

import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.entity.ProdutoEntity;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProdutoPersistenceMapperTest {

    private final ProdutoPersistenceMapper mapper = new ProdutoPersistenceMapperImpl();

    @Test
    void deveConverterIdaEVolta() {
        Produto dominio = Produto.novo("SKU", "Nome", BigDecimal.TEN);
        ProdutoEntity entity = mapper.toEntity(dominio);
        Produto deVolta = mapper.toDomain(entity);

        assertThat(deVolta.getId()).isEqualTo(dominio.getId());
        assertThat(deVolta.getSku()).isEqualTo(dominio.getSku());
        assertThat(deVolta.getNome()).isEqualTo(dominio.getNome());
        assertThat(deVolta.getPreco()).isEqualByComparingTo(dominio.getPreco());
        assertThat(deVolta.getCriadoEm()).isEqualTo(dominio.getCriadoEm());
    }

    @Test
    void deveInstanciarEntityComConstrutorPadraoViaReflexao() throws Exception {
        var ctor = ProdutoEntity.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ProdutoEntity entity = ctor.newInstance();
        assertThat(entity.getId()).isNull();
    }

    @Test
    void deveConstruirEntityDiretamente() {
        UUID id = UUID.randomUUID();
        Instant agora = Instant.now();
        ProdutoEntity entity = new ProdutoEntity(id, "S", "N", BigDecimal.ONE, agora);
        assertThat(mapper.toDomain(entity).getId()).isEqualTo(id);
    }
}
