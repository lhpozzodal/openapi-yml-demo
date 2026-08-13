package br.com.exemplo.openapiyml.catalogo.adapter.in.web;

import br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto.AtualizarProdutoRequest;
import br.com.exemplo.openapiyml.catalogo.adapter.in.web.dto.CriarProdutoRequest;
import br.com.exemplo.openapiyml.catalogo.adapter.in.web.exception.ApiExceptionHandler;
import br.com.exemplo.openapiyml.catalogo.adapter.in.web.mapper.ProdutoWebMapperImpl;
import br.com.exemplo.openapiyml.catalogo.domain.exception.DuplicateSkuException;
import br.com.exemplo.openapiyml.catalogo.domain.exception.ResourceNotFoundException;
import br.com.exemplo.openapiyml.catalogo.domain.model.Produto;
import br.com.exemplo.openapiyml.catalogo.domain.port.in.ProdutoUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
@Import({ProdutoWebMapperImpl.class, ApiExceptionHandler.class})
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProdutoUseCase produtoUseCase;

    @Test
    void deveListarProdutos() throws Exception {
        Produto produto = Produto.novo("NB-001", "Notebook", new BigDecimal("10.00"));
        when(produtoUseCase.listar()).thenReturn(List.of(produto));

        mockMvc.perform(get("/api/v1/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("NB-001"));
    }

    @Test
    void deveBuscarPorId() throws Exception {
        Produto produto = Produto.novo("NB-001", "Notebook", new BigDecimal("10.00"));
        when(produtoUseCase.buscarPorId(produto.getId())).thenReturn(produto);

        mockMvc.perform(get("/api/v1/produtos/{id}", produto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Notebook"));
    }

    @Test
    void deveRetornar404QuandoNaoEncontrar() throws Exception {
        UUID id = UUID.randomUUID();
        when(produtoUseCase.buscarPorId(id)).thenThrow(new ResourceNotFoundException("não encontrado"));

        mockMvc.perform(get("/api/v1/produtos/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"));
    }

    @Test
    void deveCriarProduto() throws Exception {
        Produto produto = Produto.novo("NB-001", "Notebook", new BigDecimal("10.00"));
        when(produtoUseCase.criar("NB-001", "Notebook", new BigDecimal("10.00"))).thenReturn(produto);

        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarProdutoRequest("NB-001", "Notebook", new BigDecimal("10.00")))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("NB-001"));
    }

    @Test
    void deveRetornar409QuandoSkuDuplicado() throws Exception {
        when(produtoUseCase.criar(any(), any(), any())).thenThrow(new DuplicateSkuException("NB-001"));

        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarProdutoRequest("NB-001", "Notebook", new BigDecimal("10.00")))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de regra de negócio"));
    }

    @Test
    void deveValidarCriacao() throws Exception {
        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"\",\"nome\":\"\",\"preco\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void deveAtualizarProduto() throws Exception {
        Produto produto = Produto.novo("NB-001", "Ultrabook", new BigDecimal("20.00"));
        when(produtoUseCase.atualizar(eq(produto.getId()), eq("Ultrabook"), eq(new BigDecimal("20.00"))))
                .thenReturn(produto);

        mockMvc.perform(put("/api/v1/produtos/{id}", produto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AtualizarProdutoRequest("Ultrabook", new BigDecimal("20.00")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ultrabook"));
    }

    @Test
    void deveRemoverProduto() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/produtos/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar400QuandoDominioRejeitar() throws Exception {
        when(produtoUseCase.criar(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("SKU deve ter entre 1 e 50 caracteres"));

        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarProdutoRequest("NB-001", "Notebook", new BigDecimal("10.00")))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void deveRetornar404AoRemoverInexistente() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("não encontrado")).when(produtoUseCase).remover(id);

        mockMvc.perform(delete("/api/v1/produtos/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar400QuandoIdInvalido() throws Exception {
        mockMvc.perform(get("/api/v1/produtos/{id}", "nao-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void deveRetornar409QuandoIntegridadeViolada() throws Exception {
        when(produtoUseCase.criar(any(), any(), any()))
                .thenThrow(new DataIntegrityViolationException(
                        "constraint", new RuntimeException("Unique index: SKU")));

        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarProdutoRequest("NB-001", "Notebook", new BigDecimal("10.00")))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de regra de negócio"));
    }

    @Test
    void deveRetornar500ComCausaOriginal() throws Exception {
        when(produtoUseCase.listar()).thenThrow(new RuntimeException("falha", new IllegalStateException("causa original")));

        mockMvc.perform(get("/api/v1/produtos"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Erro interno"))
                .andExpect(jsonPath("$.detail").value("causa original"));
    }
}
