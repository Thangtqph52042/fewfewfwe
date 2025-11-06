package com.example.webthoitrang.Controller;

import com.example.webthoitrang.DTO.Request.DashboardStatsDTO;
import com.example.webthoitrang.DTO.Request.RevenueChartDTO;
import com.example.webthoitrang.DTO.Request.StatisticsResponseDTO;
import com.example.webthoitrang.Service.StatisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/statis-list")
@CrossOrigin(origins = "http://localhost:5173") // cho phép Vue truy cập
public class StatisController {

    @Autowired
    private StatisService statisService;

    @GetMapping("/dashboard")
    public ResponseEntity<StatisticsResponseDTO> getDashboardStatistics(
            @RequestParam(required = false, defaultValue = "day") String timeType,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year
    ) {
        StatisticsResponseDTO statistics = statisService.getDashboardStatistics(timeType, month, year);
        return ResponseEntity.ok(statistics);
    }

 
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        DashboardStatsDTO stats = statisService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

   
    @GetMapping("/revenue-chart")
    public ResponseEntity<RevenueChartDTO> getRevenueChart(
            @RequestParam(required = false, defaultValue = "day") String timeType,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year
    ) {
        RevenueChartDTO chart = statisService.getRevenueChart(timeType, month, year);
        return ResponseEntity.ok(chart);
    }
}
