package br.com.exemplo.openapiyml.catalogo.adapter.in.web.mapper;

import br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto.ProdutoResponse;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import org.springframework.stereotype.Component;

@Component
public class ProdutoWebMapper {

    public ProdutoResponse toResponse(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getSku(),
                produto.getNome(),
                produto.getPreco(),
                produto.getCriadoEm()
        );
    }
}
