package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.ProductDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
@Repository
public interface ProductDetailRepository extends JpaRepository<ProductDetail, Integer> {

    List<ProductDetail> findByProductIdAndStatusIn(Integer productId, List<Integer> statuses);
    
    List<ProductDetail> findByStatus(Integer status);
    
    List<ProductDetail> findByStatusIn(List<Integer> statuses);
    
    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd WHERE pd.product.id = :productId AND pd.status IN (1, 2)")
    Integer sumQuantityByProductId(Integer productId);

    @Query("SELECT DISTINCT pd FROM ProductDetail pd " +
           "LEFT JOIN FETCH pd.product p " +
           "LEFT JOIN FETCH p.brand " +
           "LEFT JOIN FETCH pd.size " +
           "LEFT JOIN FETCH pd.color " +
           "LEFT JOIN FETCH pd.images " + 
           "WHERE pd.status = 1")
    List<ProductDetail> findAllActiveForPOS();
}