package br.com.exemplo.openapiyml.catalogo.adapter.in.web.mapper;

import br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto.ProdutoResponse;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProdutoWebMapper {

    ProdutoResponse toResponse(Produto produto);
}
