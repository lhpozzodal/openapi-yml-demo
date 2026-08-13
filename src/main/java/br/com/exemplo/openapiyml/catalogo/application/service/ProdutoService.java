package br.com.exemplo.openapiyml.catalogo.application.service;

import br.com.exemplo.openapiyml.catalogo.domain.exception.DuplicateSkuException;
import br.com.exemplo.openapiyml.catalogo.domain.exception.ResourceNotFoundException;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import br.com.exemplo.openapiyml.catalogo.domain.port.in.ProdutoUseCase;
import br.com.exemplo.openapiyml.catalogo.domain.port.out.ProdutoRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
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
        log.info("Iniciando listagem de produtos");
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Produto buscarPorId(UUID id) {
        log.info("Iniciando consulta do produto. id={}", id);
        return repository.findById(id)
                .orElseThrow(() -> {
                    return new ResourceNotFoundException("Produto não encontrado: " + id);
                });
    }

    @Override
    public Produto criar(String sku, String nome, BigDecimal preco) {
        log.info("Iniciando cadastro do produto. sku={}", sku);
        if (repository.existsBySku(sku)) {
            throw new DuplicateSkuException(sku);
        }
        return repository.save(Produto.novo(sku, nome, preco));
    }

    @Override
    public Produto atualizar(UUID id, String nome, BigDecimal preco) {
        log.info("Iniciando atualização do produto. id={}", id);
        Produto produto = buscarPorId(id);
        produto.atualizar(nome, preco);
        return repository.save(produto);
    }

    @Override
    public void remover(UUID id) {
        log.info("Iniciando exclusão do produto. id={}", id);
        buscarPorId(id);
        repository.deleteById(id);
    }
}
