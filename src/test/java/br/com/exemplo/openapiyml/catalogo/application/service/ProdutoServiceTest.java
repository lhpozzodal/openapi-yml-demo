package br.com.exemplo.openapiyml.catalogo.application.service;

import br.com.exemplo.openapiyml.catalogo.domain.exception.DuplicateSkuException;
import br.com.exemplo.openapiyml.catalogo.domain.exception.ResourceNotFoundException;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import br.com.exemplo.openapiyml.catalogo.domain.port.out.ProdutoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepositoryPort repository;

    private ProdutoService service;

    @BeforeEach
    void setUp() {
        service = new ProdutoService(repository);
    }

    @Test
    void deveListarProdutos() {
        Produto produto = Produto.novo("SKU", "Nome", BigDecimal.TEN);
        when(repository.findAll()).thenReturn(List.of(produto));

        assertThat(service.listar()).containsExactly(produto);
    }

    @Test
    void deveBuscarPorId() {
        Produto produto = Produto.novo("SKU", "Nome", BigDecimal.TEN);
        when(repository.findById(produto.getId())).thenReturn(Optional.of(produto));

        assertThat(service.buscarPorId(produto.getId())).isEqualTo(produto);
    }

    @Test
    void deveFalharQuandoNaoEncontrar() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void deveCriarProduto() {
        when(repository.existsBySku("SKU")).thenReturn(false);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Produto criado = service.criar("SKU", "Nome", BigDecimal.TEN);

        assertThat(criado.getSku()).isEqualTo("SKU");
        ArgumentCaptor<Produto> captor = ArgumentCaptor.forClass(Produto.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getNome()).isEqualTo("Nome");
    }

    @Test
    void deveRecusarSkuDuplicado() {
        when(repository.existsBySku("SKU")).thenReturn(true);

        assertThatThrownBy(() -> service.criar("SKU", "Nome", BigDecimal.TEN))
                .isInstanceOf(DuplicateSkuException.class)
                .hasMessageContaining("SKU");
    }

    @Test
    void deveAtualizarProduto() {
        Produto produto = Produto.novo("SKU", "Nome", BigDecimal.TEN);
        when(repository.findById(produto.getId())).thenReturn(Optional.of(produto));
        when(repository.save(produto)).thenReturn(produto);

        Produto atualizado = service.atualizar(produto.getId(), "Novo", new BigDecimal("5.00"));

        assertThat(atualizado.getNome()).isEqualTo("Novo");
        assertThat(atualizado.getPreco()).isEqualByComparingTo("5.00");
    }

    @Test
    void deveRemoverProduto() {
        Produto produto = Produto.novo("SKU", "Nome", BigDecimal.TEN);
        when(repository.findById(produto.getId())).thenReturn(Optional.of(produto));

        service.remover(produto.getId());

        verify(repository).deleteById(produto.getId());
    }
}
