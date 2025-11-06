package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "Voucher")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Voucher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Mã voucher là một trường bình thường, không phải computed column
    @Column(unique = true)
    private String code;

    private String name;
    private String description;
    private String discountType;
    private BigDecimal discountValue;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private BigDecimal minOrderAmount;

    // 1. ĐỔI TÊN: từ maxOrderAmount -> maxDiscountAmount
    @Column(name = "MaxDiscountAmount")
    private BigDecimal maxDiscountAmount;

    // 2. THÊM MỚI: Tổng số lượt (dùng Integer vì nó có thể là NULL)
    @Column(name = "Quantity")
    private Integer quantity;

    // 3. THÊM MỚI: Số lượt đã dùng (default 0)
    // Dùng @Builder.Default để đảm bảo khi tạo mới, giá trị này là 0
    @Column(name = "UsageCount", columnDefinition = "INT DEFAULT 0")
    @Builder.Default
    private Integer usageCount = 0;

    // 4. THÊM MỚI: Giới hạn mỗi khách (default 1)
    @Column(name = "LimitPerCustomer", columnDefinition = "INT DEFAULT 1")
    @Builder.Default
    private Integer limitPerCustomer = 1;

    // 5. SỬA KIỂU DỮ LIỆU: status trong DB là INT (1=active, 0=inactive)
    @Column(name = "Status")
    private Integer status;
}