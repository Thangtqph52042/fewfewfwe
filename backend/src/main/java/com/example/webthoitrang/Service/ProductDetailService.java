package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.ProductDetail;
import com.example.webthoitrang.Repository.ProductDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Arrays;
@Service
public class ProductDetailService {
    @Autowired
    private ProductDetailRepository repo;

   public List<ProductDetail> getAll() {
        // 1. Query này đã chứa (List<Image>) bên trong mỗi ProductDetail
        List<ProductDetail> details = repo.findAllActiveForPOS(); 

        // 2. Lặp qua để gán ảnh đại diện
        for (ProductDetail detail : details) {
            String imageUrl = null;
            
            // 3. Lấy ảnh đầu tiên trong danh sách ảnh của biến thể
            if (detail.getImages() != null && !detail.getImages().isEmpty()) {
                // Giả định trường lưu URL trong Image.java là "name"
                // dựa theo ImageController của bạn (hàm updateImage)
                imageUrl = detail.getImages().get(0).getName(); 
            }
            
            // 4. Nếu biến thể không có ảnh, lấy ảnh của sản phẩm cha
            if (imageUrl == null && detail.getProduct() != null) {
                // Giả định Product.java có trường "imageUrl"
                imageUrl = detail.getProduct().getImageUrl(); 
            }
            
            // 5. Gán vào trường @Transient để gửi về cho Vue
            detail.setPrimaryImageUrl(imageUrl);
        }
        
        return details;
    }
    public ProductDetail getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public ProductDetail save(ProductDetail productDetail) {
        return repo.save(productDetail);
    }

   public List<ProductDetail> getByProductId(Integer productId) {
        List<Integer> validStatuses = Arrays.asList(1, 2); 
        return repo.findByProductIdAndStatusIn(productId, validStatuses);
    }
    @Transactional // Đảm bảo tất cả được lưu hoặc không gì cả
    public List<ProductDetail> saveAll(List<ProductDetail> productDetails) {
        return repo.saveAll(productDetails);
    }

    @Transactional
    public ProductDetail softDelete(Integer id) {
    ProductDetail productDetail = repo.findById(id).orElse(null);
    if (productDetail != null) {
        productDetail.setStatus(3); // Chuyển trạng thái thành 0 (Ngừng bán)
        return repo.save(productDetail);
    }
    return null;
}
}
