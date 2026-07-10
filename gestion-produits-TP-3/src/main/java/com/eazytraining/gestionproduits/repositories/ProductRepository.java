package com.eazytraining.gestionproduits.repositories;

import com.eazytraining.gestionproduits.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Recherche paginée par mot-clé sur le nom (dérivée par Spring Data)
    Page<Product> findByNameContainsIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
}
