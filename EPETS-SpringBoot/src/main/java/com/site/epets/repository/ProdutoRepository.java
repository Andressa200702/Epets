package com.site.epets.repository;

import com.site.epets.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, String> {
    List<Produto> findByAtivoTrueOrderByNome();

    Optional<Produto> findByIdAndAtivoTrue(String id);
}
