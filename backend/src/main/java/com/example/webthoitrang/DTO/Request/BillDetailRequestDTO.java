package com.example.webthoitrang.DTO.Request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BillDetailRequestDTO {
    private IdWrapper productDetail;
    private int quantity;
    private double priceAtPurchase; // Vue gửi dạng number

    @Getter
    @Setter
    public static class IdWrapper {
        private Integer id;
    }
}
