package br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "produtos")
public class ProdutoEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private Instant criadoEm;

    protected ProdutoEntity() {
    }

    public ProdutoEntity(UUID id, String sku, String nome, BigDecimal preco, Instant criadoEm) {
        this.id = id;
        this.sku = sku;
        this.nome = nome;
        this.preco = preco;
        this.criadoEm = criadoEm;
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
}
