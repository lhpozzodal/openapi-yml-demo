package br.com.exemplo.openapiyml.catalogo.domain.port.in;

import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ProdutoUseCase {

    List<Produto> listar();

    Produto buscarPorId(UUID id);

    Produto criar(String sku, String nome, BigDecimal preco);

    Produto atualizar(UUID id, String nome, BigDecimal preco);

    void remover(UUID id);
}
