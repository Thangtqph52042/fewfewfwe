package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "BillDetail")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillDetail {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        @Column(name = "BillId", insertable = false, updatable = false)
        private Integer billId;

        @Column(name = "ProductDetailId",  insertable = false, updatable = false)
        private Integer productDetailId;

        @Column(name = "Quantity", nullable = false)
        private Integer quantity;

        @Column(name = "PriceAtPurchase", nullable = false, precision = 18, scale = 2)
        private BigDecimal priceAtPurchase;

        @Column(name = "Status")
        private Integer status = 1;

        // Relationships
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "BillId")
        private Bill bill;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "ProductDetailId")
        private ProductDetail productDetail;
}
