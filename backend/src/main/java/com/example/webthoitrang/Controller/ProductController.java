package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Product;
import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/product")
// @CrossOrigin(origins = "http://localhost:5174")
public class ProductController {

    @Autowired
    private ProductService service;

    @GetMapping()
    public List<Product> getAllProducts() {
        return service.getAllProductsWithTotalQuantity();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Integer id) {
        Product product = service.getById(id);
        if (product != null) {
            return ResponseEntity.ok(product);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        return service.save(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Integer id, @RequestBody Product productDetails) {
        if (service.getById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        productDetails.setId(id);
        Product savedProduct = service.save(productDetails);
        return ResponseEntity.ok(savedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
    // API để load sản phẩm cho category home page
    @GetMapping("/public")
    public List<Map<String, Object>> getPublicProducts() {
        List<Product> products = service.getActiveProducts();

        return products.stream().map(product -> {
            Map<String, Object> productMap = new HashMap<>();
            productMap.put("id", product.getId());
            productMap.put("name", product.getName());

            // Lấy price từ ProductDetail (min price từ các ProductDetail active)
            // Kiểm tra productDetails có được load không
            BigDecimal minPrice = BigDecimal.ZERO;
            if (product.getProductDetails() != null && !product.getProductDetails().isEmpty()) {
                minPrice = product.getProductDetails().stream()
                        .filter(pd -> pd.getStatus() != null && pd.getStatus() == 1)
                        .filter(pd -> pd.getPrice() != null)
                        .map(ProductDetail::getPrice)
                        .min(BigDecimal::compareTo)
                        .orElse(BigDecimal.ZERO);
            }
            productMap.put("price", minPrice.intValue());

            // Lấy imageUrl từ Product.imageUrl
            String imageUrl = product.getImageUrl();
            productMap.put("imageUrl", imageUrl);

            // Lấy colors từ ProductDetails
            List<Map<String, Object>> colors = new java.util.ArrayList<>();
            if (product.getProductDetails() != null && !product.getProductDetails().isEmpty()) {
                colors = product.getProductDetails().stream()
                        .filter(pd -> pd.getStatus() != null && pd.getStatus() == 1)
                        .filter(pd -> pd.getColor() != null)
                        .map(ProductDetail::getColor)
                        .distinct()
                        .map(color -> {
                            Map<String, Object> colorMap = new HashMap<>();
                            colorMap.put("id", color.getId());
                            colorMap.put("name", color.getName());
                            // Tạm thời để imageUrl null, có thể thêm sau
                            colorMap.put("imageUrl", null);
                            return colorMap;
                        })
                        .collect(Collectors.toList());
            }
            productMap.put("colors", colors);

            return productMap;
        }).collect(Collectors.toList());
    }
    @PostMapping("/upload")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
        // Tên "file" trong @RequestParam("file") phải khớp với key trong FormData
        // mà bạn tạo ở frontend.

        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Please select a file to upload.");
        }

        try {
            // *** GHI CHÚ QUAN TRỌNG ***
            // Chỗ này bạn sẽ cần logic để lưu file (ví dụ: vào một thư mục trên server
            // hoặc lên một dịch vụ cloud như S3, Cloudinary...).
            //
            // `ProductService` của bạn dùng để thao tác với database (Product),
            // bạn nên tạo một service riêng (ví dụ: `FileStorageService`)
            // để xử lý việc lưu trữ file.

            // Giả sử bạn có một service để lưu file:
            // String fileName = fileStorageService.save(file);

            // Tạm thời, để kiểm tra, chúng ta chỉ lấy tên file gốc:
            String fileName = file.getOriginalFilename();

            // Sau khi lưu thành công, bạn trả về tên file (hoặc URL)
            // để frontend có thể sử dụng.
            // Chúng ta trả về một Map để nó chuyển thành JSON.
            Map<String, String> response = new HashMap<>();
            response.put("fileName", fileName);
            response.put("message", "File uploaded successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Could not upload the file: " + e.getMessage());
        }
    }
}

