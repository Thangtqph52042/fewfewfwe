package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDateTime;

@Entity
@Table(name = "Bill")
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(insertable = false, updatable = false)
    private String code;

    @Column(name = "CreateDate")
    private LocalDateTime createDate = LocalDateTime.now();

    @Column(name = "UpdateDate")
    private LocalDateTime updateDate = LocalDateTime.now();

    @Column(name = "ConsigneeName", length = 255)
    private String consigneeName;

    // === SỬA LỖI Ở ĐÂY ===
    // Xóa (insertable = false, updatable = false) để cho phép lưu email
    @Column(name = "Email", length = 255)
    private String email;

    @Column(name = "PhoneNumber", length = 50)
    private String phoneNumber;

    @Column(name = "ShippingAddress", length = 255)
    private String shippingAddress;

    @Column(name = "CustomerId", insertable = false, updatable = false)
    private Integer CustomerId;

    @Column(name = "SubTotal", precision = 18, scale = 2)
    private BigDecimal subTotal = BigDecimal.ZERO;

    @Column(name = "ShippingFee", precision = 18, scale = 2)
    private BigDecimal shippingFee = BigDecimal.ZERO;

    @Column(name = "DiscountValue", precision = 18, scale = 2)
    private BigDecimal discountValue = BigDecimal.ZERO;

    @Column(name = "GrandTotal", precision = 18, scale = 2)
    private BigDecimal grandTotal = BigDecimal.ZERO;

    @Column(name = "PaymentMethodId", insertable = false, updatable = false)
    private Integer paymentMethodId;

    // === THÊM TRƯỜNG BỊ THIẾU ===
    @Column(name = "OrderType")
    private Integer orderType;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "StaffId", insertable = false, updatable = false)
    private Integer staffId;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CustomerId")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PaymentMethodId")
    private PaymentMethod paymentMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "StaffId")
    private Staff staff;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BillDetail> billDetails;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PromotionBill> promotionBills;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BillHistory> billHistories;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BillVoucher> billVouchers;

//    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//    private List<ExchangeBill> exchangeBills;
}
