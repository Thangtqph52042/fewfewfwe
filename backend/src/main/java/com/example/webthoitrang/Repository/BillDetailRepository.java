package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.BillDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BillDetailRepository extends JpaRepository<BillDetail, Integer> {
    List<BillDetail> findByBillId(Integer billId);

    List<BillDetail> findByProductDetailId(Integer productDetailId);

    boolean existsByProductDetailId(Integer productDetailId);
}
