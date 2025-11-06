package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.productDetails pd LEFT JOIN FETCH pd.color WHERE p.status = :status")
    List<Product> findByStatus(@Param("status") Integer status);
}