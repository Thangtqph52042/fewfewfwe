package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Promotion;
import com.example.webthoitrang.Service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    @Autowired
    private PromotionService service;

    @GetMapping()
    public List<Promotion> getPromotions(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            // Nếu có keyword, gọi hàm tìm kiếm
            return service.searchByName(keyword);
        } else {
            // Nếu không có keyword, lấy tất cả
            return service.getAll();
        }
    }

    // 🔹 Lấy 1 khuyến mãi theo id
    @GetMapping("/{id}")
    public Promotion getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    // 🔹 Thêm mới khuyến mãi
    @PostMapping
    public Promotion create(@RequestBody Promotion promotion) {
        return service.save(promotion);
    }

    // 🔹 Cập nhật khuyến mãi
    @PutMapping("/{id}")
    public Promotion update(@PathVariable Integer id, @RequestBody Promotion promotion) {
        promotion.setId(id);
        return service.save(promotion);
    }

    // 🔹 Xóa khuyến mãi
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

}