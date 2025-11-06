package com.example.webthoitrang.Service;

import com.example.webthoitrang.DTO.Request.DashboardStatsDTO;
import com.example.webthoitrang.DTO.Request.RevenueChartDTO;
import com.example.webthoitrang.DTO.Request.StatisticsResponseDTO;
import com.example.webthoitrang.Entity.Bill;
import com.example.webthoitrang.Repository.BillRepository;
import com.example.webthoitrang.Repository.CustomerRepository;
import com.example.webthoitrang.Repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisService {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

   
    public StatisticsResponseDTO getDashboardStatistics(String timeType, Integer month, Integer year) {
        DashboardStatsDTO dashboardStats = getDashboardStats();
        RevenueChartDTO revenueChart = getRevenueChart(timeType, month, year);

        return StatisticsResponseDTO.builder()
                .dashboardStats(dashboardStats)
                .revenueChart(revenueChart)
                .build();
    }

    public DashboardStatsDTO getDashboardStats() {
        long totalOrders = billRepository.count();

        long totalCustomers = customerRepository.count();

        long totalProducts = productRepository.count();

        List<Bill> completedBills = billRepository.findAll().stream()
                .filter(bill -> bill.getStatus() != null && bill.getStatus() == 1)
                .collect(Collectors.toList());

        BigDecimal totalRevenue = completedBills.stream()
                .map(Bill::getGrandTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return DashboardStatsDTO.builder()
                .totalOrders(totalOrders)
                .totalCustomers(totalCustomers)
                .totalProducts(totalProducts)
                .totalRevenue(totalRevenue)
                .build();
    }

    public RevenueChartDTO getRevenueChart(String timeType, Integer month, Integer year) {
        if (timeType == null) {
            timeType = "day";
        }
        if (year == null) {
            year = LocalDate.now().getYear();
        }
        if (month == null) {
            month = LocalDate.now().getMonthValue();
        }

        List<Bill> completedBills = billRepository.findAll().stream()
                .filter(bill -> bill.getStatus() != null && bill.getStatus() == 1)
                .filter(bill -> bill.getCreateDate() != null)
                .collect(Collectors.toList());

        switch (timeType.toLowerCase()) {
            case "day":
                return getRevenueByDay(completedBills, month, year);
            case "month":
                return getRevenueByMonth(completedBills, year);
            case "year":
                return getRevenueByYear(completedBills);
            default:
                return getRevenueByDay(completedBills, month, year);
        }
    }

    private RevenueChartDTO getRevenueByDay(List<Bill> bills, int month, int year) {
        YearMonth yearMonth = YearMonth.of(year, month);
        int daysInMonth = yearMonth.lengthOfMonth();

        Map<Integer, BigDecimal> revenueMap = new HashMap<>();
        for (int i = 1; i <= daysInMonth; i++) {
            revenueMap.put(i, BigDecimal.ZERO);
        }

        for (Bill bill : bills) {
            LocalDate billDate = bill.getCreateDate().atZone(ZoneId.systemDefault()).toLocalDate();
            if (billDate.getYear() == year && billDate.getMonthValue() == month) {
                int day = billDate.getDayOfMonth();
                BigDecimal currentRevenue = revenueMap.getOrDefault(day, BigDecimal.ZERO);
                BigDecimal billTotal = bill.getGrandTotal() != null ? bill.getGrandTotal() : BigDecimal.ZERO;
                revenueMap.put(day, currentRevenue.add(billTotal));
            }
        }

        List<String> labels = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();

        for (int i = 1; i <= daysInMonth; i++) {
            labels.add(i + "/" + month);
            data.add(revenueMap.get(i));
        }

        return RevenueChartDTO.builder()
                .labels(labels)
                .data(data)
                .timeType("day")
                .build();
    }

  
    private RevenueChartDTO getRevenueByMonth(List<Bill> bills, int year) {
        Map<Integer, BigDecimal> revenueMap = new HashMap<>();
        for (int i = 1; i <= 12; i++) {
            revenueMap.put(i, BigDecimal.ZERO);
        }

        for (Bill bill : bills) {
            LocalDate billDate = bill.getCreateDate().atZone(ZoneId.systemDefault()).toLocalDate();
            if (billDate.getYear() == year) {
                int month = billDate.getMonthValue();
                BigDecimal currentRevenue = revenueMap.getOrDefault(month, BigDecimal.ZERO);
                BigDecimal billTotal = bill.getGrandTotal() != null ? bill.getGrandTotal() : BigDecimal.ZERO;
                revenueMap.put(month, currentRevenue.add(billTotal));
            }
        }

        List<String> labels = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();

        for (int i = 1; i <= 12; i++) {
            labels.add("Tháng " + i);
            data.add(revenueMap.get(i));
        }

        return RevenueChartDTO.builder()
                .labels(labels)
                .data(data)
                .timeType("month")
                .build();
    }

  
    private RevenueChartDTO getRevenueByYear(List<Bill> bills) {
        int currentYear = LocalDate.now().getYear();
        Map<Integer, BigDecimal> revenueMap = new TreeMap<>();

        for (int i = currentYear - 4; i <= currentYear; i++) {
            revenueMap.put(i, BigDecimal.ZERO);
        }

        for (Bill bill : bills) {
            LocalDate billDate = bill.getCreateDate().atZone(ZoneId.systemDefault()).toLocalDate();
            int year = billDate.getYear();
            if (year >= currentYear - 4 && year <= currentYear) {
                BigDecimal currentRevenue = revenueMap.getOrDefault(year, BigDecimal.ZERO);
                BigDecimal billTotal = bill.getGrandTotal() != null ? bill.getGrandTotal() : BigDecimal.ZERO;
                revenueMap.put(year, currentRevenue.add(billTotal));
            }
        }

        List<String> labels = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();

        for (Map.Entry<Integer, BigDecimal> entry : revenueMap.entrySet()) {
            labels.add("Năm " + entry.getKey());
            data.add(entry.getValue());
        }

        return RevenueChartDTO.builder()
                .labels(labels)
                .data(data)
                .timeType("year")
                .build();
    }
}

