package com.example.webthoitrang.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "PromotionBill")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PromotionBill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY) // Sửa: Thêm FetchType.LAZY
    @JoinColumn(name = "PromotionId")
    @JsonIgnore
    private Promotion promotion;

    // === SỬA LẠI HOÀN TOÀN KHỐI NÀY ===
    @ManyToOne(fetch = FetchType.LAZY) // 1. Thêm @ManyToOne
    @JoinColumn(name = "BillId") // 2. Chỉ định cột khóa ngoại trong DB
    @JsonIgnore // 3. Thêm @JsonIgnore để tránh lỗi vòng lặp
    private Bill bill; // 4. Đổi tên và kiểu dữ liệu
    // === KẾT THÚC SỬA ===
}