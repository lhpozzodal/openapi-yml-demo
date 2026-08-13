package br.com.exemplo.openapiyml.catalogo.adapter.out.persistence;

import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.mapper.ProdutoPersistenceMapper;
import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.repository.ProdutoJpaRepository;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import br.com.exemplo.openapiyml.catalogo.domain.port.out.ProdutoRepositoryPort;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Retry(name = "produtoPersistence")
public class ProdutoPersistenceAdapter implements ProdutoRepositoryPort {

    private final ProdutoJpaRepository jpaRepository;
    private final ProdutoPersistenceMapper mapper;

    public ProdutoPersistenceAdapter(ProdutoJpaRepository jpaRepository, ProdutoPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Produto> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Produto> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySku(String sku) {
        return jpaRepository.existsBySku(sku);
    }

    @Override
    public Produto save(Produto produto) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(produto)));
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
