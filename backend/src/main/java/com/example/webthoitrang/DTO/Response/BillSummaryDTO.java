package com.example.webthoitrang.DTO.Response;
import com.example.webthoitrang.Entity.Bill;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class BillSummaryDTO {

    private Integer id;
    private String code;
    private LocalDateTime createDate;
    private String customerName;
    private String customerPhone;
    private String staffName;
    private BigDecimal grandTotal;
    private Integer status;

    // === 1. THÊM TRƯỜNG BỊ THIẾU VÀO DTO ===
    private Integer orderType;

    public static BillSummaryDTO fromEntity(Bill bill) {
        if (bill == null) return null;

        // Xử lý an toàn cho các trường có thể null (Lazy-loaded)
        String staffName = (bill.getStaff() != null) ? bill.getStaff().getName() : "N/A";

        // Lấy tên khách hàng từ ConsigneeName (để hiển thị "Chung" thay vì "Khách lẻ")
        String customerDisplayName = bill.getConsigneeName() != null ? bill.getConsigneeName() : "N/A";

        // Nếu tên là "Khách lẻ", thử lấy tên từ Customer (nếu có)
        if ("N/A".equals(customerDisplayName) && bill.getCustomer() != null) {
            customerDisplayName = bill.getCustomer().getName();
        }

        return BillSummaryDTO.builder()
                .id(bill.getId())
                .code(bill.getCode())
                .createDate(bill.getCreateDate())
                .customerName(customerDisplayName) // Dùng tên người nhận hàng
                .customerPhone(bill.getPhoneNumber() != null ? bill.getPhoneNumber() : "N/A")
                .staffName(staffName)
                .grandTotal(bill.getGrandTotal())
                .status(bill.getStatus())

                // === 2. GÁN GIÁ TRỊ TỪ ENTITY SANG DTO ===
                .orderType(bill.getOrderType())

                .build();
    }
}