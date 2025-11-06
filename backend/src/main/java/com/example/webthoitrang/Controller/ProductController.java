package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Product;
import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Service.ProductService;
import com.example.webthoitrang.Repository.ProductDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/product")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class ProductController {

    @Autowired
    private ProductService service;

    @Autowired
    private ProductDetailRepository productDetailRepository;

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

            // Load ProductDetails một cách rõ ràng để đảm bảo có dữ liệu
            List<ProductDetail> productDetails = productDetailRepository.findByProductIdAndStatusIn(
                    product.getId(),
                    Arrays.asList(1) // Chỉ lấy các biến thể đang hoạt động (status = 1)
            );

            // Lấy price từ ProductDetail (min price từ các ProductDetail active)
            BigDecimal minPrice = BigDecimal.ZERO;
            if (productDetails != null && !productDetails.isEmpty()) {
                minPrice = productDetails.stream()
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
            if (productDetails != null && !productDetails.isEmpty()) {
                colors = productDetails.stream()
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
        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Please select a file to upload.");
        }

        try {
            Path rootLocation = Paths.get("uploads");
            
            if (!Files.exists(rootLocation)) {
                Files.createDirectories(rootLocation);
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String uniqueFileName = UUID.randomUUID().toString() + extension;
            Path destinationFile = rootLocation.resolve(uniqueFileName).normalize().toAbsolutePath();

            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

            String fileUrl = org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/")
                    .path(uniqueFileName)
                    .toUriString();

            Map<String, String> response = new HashMap<>();
            response.put("url", fileUrl);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Could not upload the file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}

