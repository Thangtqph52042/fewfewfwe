package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Bill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // 1. IMPORT THÊM CÁI NÀY
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
// 2. THÊM JpaSpecificationExecutor<Bill> VÀO SAU DẤU PHẨY
public interface BillRepository extends JpaRepository<Bill, Integer>, JpaSpecificationExecutor<Bill> {

    // (Các hàm cũ của bạn giữ nguyên)
    Bill findTopByOrderByIdDesc();

    Page<Bill> findByStatus(Integer status, Pageable pageable);

    List<Bill> findByStatus(Integer status);

    Bill findByCode(String code); // (Tôi đoán bạn có hàm này)

    List<Bill> findByCustomer_Id(Integer customerId);

    List<Bill> findByCreateDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<Bill> findByStaff_Id(Integer staffId);
}