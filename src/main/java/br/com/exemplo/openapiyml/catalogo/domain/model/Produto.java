package br.com.exemplo.openapiyml.catalogo.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Produto {

    private final UUID id;
    private final String sku;
    private String nome;
    private BigDecimal preco;
    private final Instant criadoEm;

    public Produto(UUID id, String sku, String nome, BigDecimal preco, Instant criadoEm) {
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.sku = validarSku(sku);
        this.nome = validarNome(nome);
        this.preco = validarPreco(preco);
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
    }

    public static Produto novo(String sku, String nome, BigDecimal preco) {
        return new Produto(UUID.randomUUID(), sku, nome, preco, Instant.now());
    }

    public void atualizar(String nome, BigDecimal preco) {
        this.nome = validarNome(nome);
        this.preco = validarPreco(preco);
    }

    public UUID getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    private static String validarSku(String sku) {
        if (sku == null || sku.isBlank() || sku.length() > 50) {
            throw new IllegalArgumentException("SKU deve ter entre 1 e 50 caracteres");
        }
        return sku.trim();
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank() || nome.length() > 120) {
            throw new IllegalArgumentException("Nome deve ter entre 1 e 120 caracteres");
        }
        return nome.trim();
    }

    private static BigDecimal validarPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preço deve ser maior ou igual a zero");
        }
        return preco;
    }
}
