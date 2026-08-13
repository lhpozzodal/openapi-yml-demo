package br.com.exemplo.openapiyml.catalogo.application.service;

import br.com.exemplo.openapiyml.catalogo.domain.exception.DuplicateSkuException;
import br.com.exemplo.openapiyml.catalogo.domain.exception.ResourceNotFoundException;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import br.com.exemplo.openapiyml.catalogo.domain.port.in.ProdutoUseCase;
import br.com.exemplo.openapiyml.catalogo.domain.port.out.ProdutoRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProdutoService implements ProdutoUseCase {

    private final ProdutoRepositoryPort repository;

    public ProdutoService(ProdutoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Produto> listar() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Produto buscarPorId(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado: " + id));
    }

    @Override
    public Produto criar(String sku, String nome, BigDecimal preco) {
        if (repository.existsBySku(sku)) {
            throw new DuplicateSkuException(sku);
        }
        return repository.save(Produto.novo(sku, nome, preco));
    }

    @Override
    public Produto atualizar(UUID id, String nome, BigDecimal preco) {
        Produto produto = buscarPorId(id);
        produto.atualizar(nome, preco);
        return repository.save(produto);
    }

    @Override
    public void remover(UUID id) {
        buscarPorId(id);
        repository.deleteById(id);
    }
}
