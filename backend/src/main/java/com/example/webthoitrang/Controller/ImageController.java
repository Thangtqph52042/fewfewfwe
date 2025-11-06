package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Image;
import com.example.webthoitrang.Service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Service.ProductDetailService;
import org.springframework.http.HttpStatus;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/image-list")
// @CrossOrigin(origins = "http://localhost:5174")
public class ImageController {
    @Autowired
    private ImageService service;

    @Autowired
    private ProductDetailService productDetailService;

    @GetMapping()
    public List<Image> getAllImages() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Image> getImageById(@PathVariable Integer id) {
        Image image = service.getById(id);
        if (image != null) {
            return ResponseEntity.ok(image);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> createImage(@RequestBody Image image) {
        // 1. Lấy đối tượng ProductDetail không đầy đủ từ request
        ProductDetail partialProductDetail = image.getProductDetail();

        // 2. Kiểm tra xem ProductDetail và ID của nó có tồn tại không
        if (partialProductDetail == null || partialProductDetail.getId() == null) {
            return ResponseEntity.badRequest().body("ProductDetail ID không được để trống");
        }

        // 3. Dùng ID để lấy TOÀN BỘ thông tin ProductDetail từ database
        ProductDetail fullProductDetail = productDetailService.getById(partialProductDetail.getId());

        if (fullProductDetail == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body("Không tìm thấy ProductDetail với ID: " + partialProductDetail.getId());
        }

        // 4. Thay thế đối tượng không đầy đủ bằng đối tượng đầy đủ đã được quản lý
        image.setProductDetail(fullProductDetail);
        
        // 5. Thiết lập ngày tạo và lưu đối tượng Image hoàn chỉnh
        image.setCreateDate(new Date());
        Image savedImage = service.save(image);
        
        return ResponseEntity.ok(savedImage);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Image> updateImage(@PathVariable Integer id, @RequestBody Image imageDetails) {
        Image existingImage = service.getById(id);
        if (existingImage != null) {
            existingImage.setName(imageDetails.getName());
            
            // Cập nhật ProductDetail nếu được cung cấp trong request body
            if (imageDetails.getProductDetail() != null) {
                existingImage.setProductDetail(imageDetails.getProductDetail());
            }

            existingImage.setUpdateDate(new Date()); // Tự động đặt ngày cập nhật là thời gian hiện tại
            
            return ResponseEntity.ok(service.save(existingImage));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteImage(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Thêm endpoint này vào Controller
    @GetMapping("/first-image/by-product-detail/{detailId}")
    public ResponseEntity<Image> getFirstImage(@PathVariable Integer detailId) {
        return service.getFirstImageForProductDetail(detailId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-product-detail/{detailId}")
    public ResponseEntity<List<Image>> getImagesByDetailId(@PathVariable Integer detailId) {
        List<Image> images = service.getImagesByProductDetailId(detailId);
        return ResponseEntity.ok(images);
    }
}

