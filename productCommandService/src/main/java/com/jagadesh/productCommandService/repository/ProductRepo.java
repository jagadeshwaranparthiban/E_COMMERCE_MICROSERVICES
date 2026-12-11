package com.jagadesh.productCommandService.repository;

import com.jagadesh.productCommandService.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface ProductRepo extends JpaRepository<Product,Long> {
    Optional<Product> findByName(String productName);

    @Query("SELECT p.name FROM Product p WHERE p.name IN :names")
    Set<String> findExistingNames(@Param("names") Collection<String> names);
}
