package com.example.webthoitrang.DTO.Request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueChartDTO {
    private List<String> labels; // Nhãn (ngày, tháng)
    private List<BigDecimal> data; // Dữ liệu doanh thu
    private String timeType; // "day", "month", "year"
}

