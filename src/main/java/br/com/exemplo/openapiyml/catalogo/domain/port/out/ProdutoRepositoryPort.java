package br.com.exemplo.openapiyml.catalogo.domain.port.out;

import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProdutoRepositoryPort {

    List<Produto> findAll();

    Optional<Produto> findById(UUID id);

    boolean existsBySku(String sku);

    Produto save(Produto produto);

    void deleteById(UUID id);
}
