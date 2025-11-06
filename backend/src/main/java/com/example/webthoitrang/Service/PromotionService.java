package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Promotion;
import com.example.webthoitrang.Repository.PromotionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PromotionService {

    @Autowired
    private PromotionRepository repo;

    // Lấy tất cả khuyến mãi
    public List<Promotion> getAll() {
        return repo.findAll();
    }

    // Lấy khuyến mãi theo ID
    public Promotion getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    // Thêm hoặc cập nhật khuyến mãi
    public Promotion save(Promotion promotion) {
        return repo.save(promotion);
    }

    // Xóa khuyến mãi theo ID
    public void delete(Integer id) {
        repo.deleteById(id);
    }

    // Tìm kiếm khuyến mãi theo tên (không phân biệt hoa thường)
    public List<Promotion> searchByName(String keyword) {
        return repo.findByNameContainingIgnoreCase(keyword);
    }
}
