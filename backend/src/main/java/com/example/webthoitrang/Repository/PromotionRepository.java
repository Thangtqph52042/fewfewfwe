package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Integer> {

    // Tìm kiếm khuyến mãi theo tên (không phân biệt hoa thường)
    List<Promotion> findByNameContainingIgnoreCase(String keyword);

}
