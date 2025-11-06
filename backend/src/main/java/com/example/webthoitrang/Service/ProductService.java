package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Product;
import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Repository.ProductRepository;
import com.example.webthoitrang.Repository.ProductDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductDetailRepository productDetailRepository;
    public List<Product> getAll() {
        return productRepository.findAll();
    }
    @Transactional(readOnly = true)
    public List<Product> getActiveProducts() {
        return productRepository.findByStatus(1);
    }



    // API này được gọi bởi ProductController
    public List<Product> getAllProductsWithTotalQuantity() {
        // 1. Lấy tất cả sản phẩm cha (chỉ lấy sản phẩm đang hoạt động, status = 1)
        List<Product> products = productRepository.findAll().stream()
                .filter(p -> p.getStatus() == 1)
                .collect(Collectors.toList());

        // 2. Lặp qua từng sản phẩm để lấy thông tin chi tiết
        for (Product product : products) {
            // Lấy tất cả các biến thể đang hoạt động của sản phẩm
            List<ProductDetail> details = productDetailRepository.findByProductIdAndStatusIn(
                    product.getId(),
                    Arrays.asList(1) // Chỉ lấy các biến thể đang hoạt động (status = 1)
            );

            if (details.isEmpty()) {
                // Nếu không có biến thể, gán giá trị rỗng
                product.setQuantity(0);
                product.setSizes(new HashSet<>());
                product.setColors(new HashSet<>());
                product.setPrices(Collections.singletonMap("default", BigDecimal.ZERO));
                product.setCreatedAt(null); // Hoặc một ngày mặc định
                continue;
            }

            // 3. Tổng hợp thông tin từ các biến thể
            Set<String> sizes = new HashSet<>();
            Set<String> colors = new HashSet<>();
            BigDecimal defaultPrice = details.get(0).getPrice(); // Lấy giá của biến thể đầu tiên làm giá mặc định
            Date earliestCreateDate = details.get(0).getCreateDate(); // Lấy ngày tạo đầu tiên để sắp xếp

            int totalQuantity = 0;

            for (ProductDetail detail : details) {
                // Giả định Size và Color có getName(). Thay đổi nếu cần.
                if (detail.getSize() != null) {
                    sizes.add(detail.getSize().getName());
                }
                if (detail.getColor() != null) {
                    colors.add(detail.getColor().getName());
                }

                totalQuantity += (detail.getQuantity() != null ? detail.getQuantity() : 0);

                // Lấy ngày tạo sớm nhất
                if (detail.getCreateDate() != null && (earliestCreateDate == null || detail.getCreateDate().before(earliestCreateDate))) {
                    earliestCreateDate = detail.getCreateDate();
                }
            }

            // 4. Gán dữ liệu tổng hợp vào các trường @Transient của Product
            product.setQuantity(totalQuantity);
            product.setSizes(sizes);
            product.setColors(colors);
            product.setPrices(Collections.singletonMap("default", defaultPrice));
            product.setCreatedAt(earliestCreateDate);
        }

        return products;
    }

    // Các phương thức CRUD cơ bản khác
    public Product save(Product product) {
        return productRepository.save(product);
    }

    public Product getById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    public void delete(Integer id) {
        // Nên là xóa mềm (cập nhật status)
        Product product = getById(id);
        if (product != null) {
            product.setStatus(0); // 0 = Đã xóa
            productRepository.save(product);
        }
    }
}