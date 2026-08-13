package br.com.exemplo.openapiyml.catalogo.adapter.in.web;

import br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto.AtualizarProdutoRequest;
import br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto.CriarProdutoRequest;
import br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto.ProdutoResponse;
import br.com.exemplo.openapiyml.catalogo.adapter.in.web.mapper.ProdutoWebMapper;
import br.com.exemplo.openapiyml.catalogo.domain.port.in.ProdutoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/produtos")
public class ProdutoController {

    private final ProdutoUseCase produtoUseCase;
    private final ProdutoWebMapper mapper;

    public ProdutoController(ProdutoUseCase produtoUseCase, ProdutoWebMapper mapper) {
        this.produtoUseCase = produtoUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ProdutoResponse> listar() {
        return produtoUseCase.listar().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProdutoResponse buscar(@PathVariable UUID id) {
        return mapper.toResponse(produtoUseCase.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody CriarProdutoRequest request) {
        var criado = produtoUseCase.criar(request.sku(), request.nome(), request.preco());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(criado));
    }

    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable UUID id, @Valid @RequestBody AtualizarProdutoRequest request) {
        return mapper.toResponse(produtoUseCase.atualizar(id, request.nome(), request.preco()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        produtoUseCase.remover(id);
        return ResponseEntity.noContent().build();
    }
}
