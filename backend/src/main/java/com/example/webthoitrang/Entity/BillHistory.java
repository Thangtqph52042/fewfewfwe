package com.example.webthoitrang.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

@Entity
@Table(name = "BillHistory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicInsert // (Nên có)
@DynamicUpdate // (Nên có)
public class BillHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BillId")
    private Bill bill;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "Note")
    private String note;

    // === SỬA LỖI Ở ĐÂY ===
    // @CreationTimestamp // 2. XÓA BỎ DÒNG NÀY

    // 3. THÊM (insertable = false) ĐỂ BÁO CHO JPA BIẾT DB SẼ TỰ ĐỘNG TẠO NGÀY
    @Column(name = "UpdateDate", updatable = false, insertable = false)
    private LocalDateTime updateDate;
    // === KẾT THÚC SỬA LỖI ===
}