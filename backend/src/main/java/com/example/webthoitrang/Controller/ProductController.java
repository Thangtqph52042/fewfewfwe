package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Product;
import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Entity.Category;
import com.example.webthoitrang.Entity.Color;
import com.example.webthoitrang.Entity.Size;
import com.example.webthoitrang.Service.ProductService;
import com.example.webthoitrang.Service.CategoryService;
import com.example.webthoitrang.Service.ColorService;
import com.example.webthoitrang.Service.SizeService;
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

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ColorService colorService;

    @Autowired
    private SizeService sizeService;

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
    // API để load sản phẩm cho category home page với filter
    @GetMapping("/public")
    public List<Map<String, Object>> getPublicProducts(
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) List<Integer> colorIds,
            @RequestParam(required = false) List<Integer> sizeIds,
            @RequestParam(required = false, defaultValue = "newest") String sortBy
    ) {
        List<Product> products = service.getActiveProducts();

        // Filter theo category
        if (categoryId != null) {
            products = products.stream()
                    .filter(p -> p.getCategory() != null && p.getCategory().getId().equals(categoryId))
                    .collect(Collectors.toList());
        }

        return products.stream()
                .map(product -> {
                    // Load ProductDetails một cách rõ ràng để đảm bảo có dữ liệu
                    List<ProductDetail> productDetails = productDetailRepository.findByProductIdAndStatusIn(
                            product.getId(),
                            Arrays.asList(1) // Chỉ lấy các biến thể đang hoạt động (status = 1)
                    );

                    // Filter theo color nếu có
                    if (colorIds != null && !colorIds.isEmpty() && productDetails != null) {
                        List<ProductDetail> filteredByColor = productDetails.stream()
                                .filter(pd -> pd.getColor() != null && colorIds.contains(pd.getColor().getId()))
                                .collect(Collectors.toList());
                        if (filteredByColor.isEmpty()) {
                            return null; // Không có biến thể nào khớp với màu
                        }
                        productDetails = filteredByColor;
                    }

                    // Filter theo size nếu có
                    if (sizeIds != null && !sizeIds.isEmpty() && productDetails != null) {
                        List<ProductDetail> filteredBySize = productDetails.stream()
                                .filter(pd -> pd.getSize() != null && sizeIds.contains(pd.getSize().getId()))
                                .collect(Collectors.toList());
                        if (filteredBySize.isEmpty()) {
                            return null; // Không có biến thể nào khớp với size
                        }
                        productDetails = filteredBySize;
                    }

                    // Lấy price từ ProductDetail (min price từ các ProductDetail active)
                    BigDecimal productMinPrice = BigDecimal.ZERO;
                    if (productDetails != null && !productDetails.isEmpty()) {
                        productMinPrice = productDetails.stream()
                                .filter(pd -> pd.getPrice() != null)
                                .map(ProductDetail::getPrice)
                                .min(BigDecimal::compareTo)
                                .orElse(BigDecimal.ZERO);
                    }

                    // Filter theo price range
                    if (productMinPrice != null) {
                        int priceValue = productMinPrice.intValue();
                        if (priceValue < (minPrice == null ? 0 : minPrice) ||
                            priceValue > (maxPrice == null ? Integer.MAX_VALUE : maxPrice)) {
                            return null;
                        }
                    }

                    Map<String, Object> productMap = new HashMap<>();
                    productMap.put("id", product.getId());
                    productMap.put("name", product.getName());
                    productMap.put("price", productMinPrice.intValue());
                    productMap.put("imageUrl", product.getImageUrl());

                    // Lấy colors từ ProductDetails (tất cả, không chỉ filtered)
                    List<ProductDetail> allProductDetails = productDetailRepository.findByProductIdAndStatusIn(
                            product.getId(),
                            Arrays.asList(1)
                    );
                    List<Map<String, Object>> colors = new java.util.ArrayList<>();
                    if (allProductDetails != null && !allProductDetails.isEmpty()) {
                        colors = allProductDetails.stream()
                                .filter(pd -> pd.getColor() != null)
                                .map(ProductDetail::getColor)
                                .distinct()
                                .map(color -> {
                                    Map<String, Object> colorMap = new HashMap<>();
                                    colorMap.put("id", color.getId());
                                    colorMap.put("name", color.getName());
                                    colorMap.put("imageUrl", null);
                                    return colorMap;
                                })
                                .collect(Collectors.toList());
                    }
                    productMap.put("colors", colors);

                    return productMap;
                })
                .filter(productMap -> productMap != null) // Loại bỏ sản phẩm không khớp filter
                .sorted((p1, p2) -> {
                    // Sorting logic
                    switch (sortBy) {
                        case "price-asc":
                            return Integer.compare((Integer) p1.get("price"), (Integer) p2.get("price"));
                        case "price-desc":
                            return Integer.compare((Integer) p2.get("price"), (Integer) p1.get("price"));
                        case "name":
                            return ((String) p1.get("name")).compareTo((String) p2.get("name"));
                        case "newest":
                        default:
                            return 0; // Giữ nguyên thứ tự (mặc định là newest từ DB)
                    }
                })
                .collect(Collectors.toList());
    }
    // API lấy danh sách categories đang hoạt động
    @GetMapping("/filters/categories")
    public List<Category> getActiveCategories() {
        return categoryService.getAll().stream()
                .filter(c -> c.getStatus() == 1)
                .collect(Collectors.toList());
    }

    // API lấy danh sách colors đang hoạt động
    @GetMapping("/filters/colors")
    public List<Color> getActiveColors() {
        return colorService.getAll().stream()
                .filter(c -> c.getStatus() == 1)
                .collect(Collectors.toList());
    }

    // API lấy danh sách sizes đang hoạt động
    @GetMapping("/filters/sizes")
    public List<Size> getActiveSizes() {
        return sizeService.getAll().stream()
                .filter(s -> s.getStatus() == 1)
                .collect(Collectors.toList());
    }

    // API lấy giá min/max để hiển thị price slider
    @GetMapping("/filters/price-range")
    public Map<String, Integer> getPriceRange() {
        List<ProductDetail> allDetails = productDetailRepository.findByStatusIn(Arrays.asList(1));
        
        int minPrice = 0;
        int maxPrice = 3000000; // Default
        
        if (!allDetails.isEmpty()) {
            minPrice = allDetails.stream()
                    .filter(pd -> pd.getPrice() != null)
                    .map(pd -> pd.getPrice().intValue())
                    .min(Integer::compareTo)
                    .orElse(0);
            
            maxPrice = allDetails.stream()
                    .filter(pd -> pd.getPrice() != null)
                    .map(pd -> pd.getPrice().intValue())
                    .max(Integer::compareTo)
                    .orElse(3000000);
        }
        
        Map<String, Integer> range = new HashMap<>();
        range.put("min", minPrice);
        range.put("max", maxPrice);
        return range;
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

