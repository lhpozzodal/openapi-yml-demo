package br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.mapper;

import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.entity.ProdutoEntity;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import org.springframework.stereotype.Component;

@Component
public class ProdutoPersistenceMapper {

    public ProdutoEntity toEntity(Produto produto) {
        return new ProdutoEntity(
                produto.getId(),
                produto.getSku(),
                produto.getNome(),
                produto.getPreco(),
                produto.getCriadoEm()
        );
    }

    public Produto toDomain(ProdutoEntity entity) {
        return new Produto(
                entity.getId(),
                entity.getSku(),
                entity.getNome(),
                entity.getPreco(),
                entity.getCriadoEm()
        );
    }
}
