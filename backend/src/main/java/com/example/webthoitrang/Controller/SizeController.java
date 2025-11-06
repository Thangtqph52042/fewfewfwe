package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Size;
import com.example.webthoitrang.Service.SizeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/size-list")
// @CrossOrigin(origins = "http://localhost:5174")
public class SizeController {

    @Autowired
    private SizeService service;

    // Lấy tất cả màu sắc
    @GetMapping()
    public List<Size> getAllSizes() {
        return service.getAll();
    }

    // Lấy một màu theo ID
    @GetMapping("/{id}")
    public ResponseEntity<Size> getSizeById(@PathVariable Integer id) {
        Size  size = service.getById(id);
        if ( size != null) {
            return ResponseEntity.ok( size);
        }
        return ResponseEntity.notFound().build();
    }

    // Lưu (Thêm mới) một màu
    @PostMapping
    public  Size createSize(@RequestBody Size size) {
        if (size.getStatus() == null) {
            size.setStatus(1);
        }
        return service.save(size);
    }

    // Cập nhật một màu
    @PutMapping("/{id}")
    public ResponseEntity<Size> updateSize(@PathVariable Integer id, @RequestBody Size sizeDetails) {
        Size existingSize = service.getById(id);
        if (existingSize != null) {
            existingSize.setName(sizeDetails.getName());
            if (sizeDetails.getStatus() == null) {
                existingSize.setStatus(1);
            } else {
                existingSize.setStatus(sizeDetails.getStatus());
            }
            return ResponseEntity.ok(service.save(existingSize));
        }
        return ResponseEntity.notFound().build();
    }

    // Xóa một màu
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSize(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); 
    }
}
