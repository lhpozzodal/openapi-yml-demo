package br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.repository;

import br.com.exemplo.openapiyml.catalogo.adapter.out.persistence.entity.ProdutoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProdutoJpaRepository extends JpaRepository<ProdutoEntity, UUID> {

    boolean existsBySku(String sku);
}
