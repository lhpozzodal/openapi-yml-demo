package br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.mapper;

import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.entity.ProdutoEntity;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProdutoPersistenceMapper {

    ProdutoEntity toEntity(Produto produto);

    Produto toDomain(ProdutoEntity entity);
}
