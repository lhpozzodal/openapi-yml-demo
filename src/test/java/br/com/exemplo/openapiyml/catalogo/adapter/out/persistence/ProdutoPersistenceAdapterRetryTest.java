package br.com.exemplo.openapiyml.catalogo.adapter.out.persistence;

import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.entity.ProdutoEntity;
import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.mapper.ProdutoPersistenceMapperImpl;
import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.repository.ProdutoJpaRepository;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import br.com.exemplo.openapiyml.catalogo.domain.port.out.ProdutoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class ProdutoPersistenceAdapterRetryTest {

    @Autowired
    private ProdutoRepositoryPort repository;

    @MockitoBean
    private ProdutoJpaRepository jpaRepository;

    @Test
    void deveRetentarConsultaQuandoPersistenciaFalhar() {
        UUID id = UUID.randomUUID();
        Produto produto = Produto.novo("SKU", "Nome", BigDecimal.TEN);
        ProdutoEntity entity = new ProdutoPersistenceMapperImpl().toEntity(produto);

        when(jpaRepository.findById(id))
                .thenThrow(new QueryTimeoutException("timeout"))
                .thenThrow(new QueryTimeoutException("timeout"))
                .thenReturn(Optional.of(entity));

        Optional<Produto> resultado = repository.findById(id);

        assertThat(resultado).isPresent();
        verify(jpaRepository, times(3)).findById(id);
    }

    @Test
    void deveFalharAposTresTentativas() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.findById(id)).thenThrow(new QueryTimeoutException("timeout"));

        assertThatThrownBy(() -> repository.findById(id))
                .isInstanceOf(QueryTimeoutException.class);
        verify(jpaRepository, times(3)).findById(id);
    }
}
