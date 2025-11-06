package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Color;
import com.example.webthoitrang.Service.ColorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/color-list")
// @CrossOrigin(origins = "http://localhost:5174")
public class ColorController {

    @Autowired
    private ColorService service;

    // Lấy tất cả màu sắc
    @GetMapping()
    public List<Color> getAllColors() {
        return service.getAll();
    }

    // Lấy một màu theo ID
    @GetMapping("/{id}")
    public ResponseEntity<Color> getColorById(@PathVariable Integer id) {
        Color color = service.getById(id);
        if (color != null) {
            return ResponseEntity.ok(color);
        }
        return ResponseEntity.notFound().build();
    }

    // Lưu (Thêm mới) một màu
    @PostMapping
    public Color createColor(@RequestBody Color color) {
        if (color.getStatus() == null) {
            color.setStatus(1);
        }
        return service.save(color);
    }

    // Cập nhật một màu
    @PutMapping("/{id}")
    public ResponseEntity<Color> updateColor(@PathVariable Integer id, @RequestBody Color colorDetails) {
        Color existingColor = service.getById(id);
        if (existingColor != null) {
            existingColor.setName(colorDetails.getName());
            existingColor.setCode(colorDetails.getCode());
            if (colorDetails.getStatus() == null) {
                existingColor.setStatus(1);
            } else {
                existingColor.setStatus(colorDetails.getStatus());
            }
            return ResponseEntity.ok(service.save(existingColor));
        }
        return ResponseEntity.notFound().build();
    }

    // Xóa một màu
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteColor(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); // Trả về status 204 No Content
    }
}
