package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.BillDetail;
import com.example.webthoitrang.Repository.BillDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BillDetailService {

    @Autowired
    private BillDetailRepository repo;

    // Sửa tên: getAllBillDetails
    public List<BillDetail> getAllBillDetails() {
        return repo.findAll();
    }

    // Sửa tên: getBillDetailById
    public BillDetail getBillDetailById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    // Thêm: getBillDetailsByBillId (Cần phương thức này trong Repository)
    public List<BillDetail> getBillDetailsByBillId(Integer billId) {
        return repo.findByBillId(billId);
    }

    // Thêm: getBillDetailsByProductDetailId (Cần phương thức này trong Repository)
    public List<BillDetail> getBillDetailsByProductDetailId(Integer productDetailId) {
        return repo.findByProductDetailId(productDetailId);
    }

    // Sửa tên: createBillDetail
    public BillDetail createBillDetail(BillDetail billDetail) {
        return repo.save(billDetail);
    }

    // Thêm: createMultipleBillDetails
    public List<BillDetail> createMultipleBillDetails(List<BillDetail> billDetails) {
        return repo.saveAll(billDetails);
    }

    // Sửa tên: updateBillDetail
    public BillDetail updateBillDetail(BillDetail billDetail) {
        return repo.save(billDetail);
    }

    // Thêm: updateBillDetailStatus
    public BillDetail updateBillDetailStatus(Integer id, Integer status) {
        BillDetail detail = getBillDetailById(id);
        if (detail != null) {
            detail.setStatus(status);
            return repo.save(detail);
        }
        return null;
    }

    // Thêm: updateBillDetailQuantity
    public BillDetail updateBillDetailQuantity(Integer id, Integer quantity) {
        BillDetail detail = getBillDetailById(id);
        if (detail != null) {
            detail.setQuantity(quantity);
            return repo.save(detail);
        }
        return null;
    }

    // Sửa tên: deleteBillDetail
    public void deleteBillDetail(Integer id) {
        repo.deleteById(id);
    }

    // Thêm: deleteMultipleBillDetails
    public void deleteMultipleBillDetails(List<Integer> ids) {
        repo.deleteAllById(ids);
    }

    // Thêm: getBillDetailsSummary (Cần query phức tạp)
    public Map<String, Object> getBillDetailsSummary(Integer billId) {
        // Cần viết logic hoặc Query tùy chỉnh
        return null;
    }

    // Thêm: isProductDetailInBills
    public boolean isProductDetailInBills(Integer productDetailId) {
        return repo.existsByProductDetailId(productDetailId);
    }

    // Thêm: getTopSellingProducts (Cần query phức tạp trong Repository)
    public List<Map<String, Object>> getTopSellingProducts(int limit) {
        // Cần viết logic hoặc Query tùy chỉnh
        return null;
    }
}