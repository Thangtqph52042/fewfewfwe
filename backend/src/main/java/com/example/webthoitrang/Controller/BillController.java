package com.example.webthoitrang.Controller;

import com.example.webthoitrang.DTO.Response.*;
import com.example.webthoitrang.Entity.Bill;
import com.example.webthoitrang.Service.BillService;
import com.example.webthoitrang.DTO.Request.BillRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Collections;
import java.util.Comparator;
@RestController
@RequestMapping("/api/bills")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class BillController {

    @Autowired
    private BillService billService;

    // (Hàm convertToBillResponseDTO giữ nguyên)
    private BillResponseDTO convertToBillResponseDTO(Bill bill) {
        if (bill == null) {
            return null;
        }

        // --- (Logic convert BillDetail giữ nguyên) ---
        List<BillDetailResponseDTO> detailDTOs = new ArrayList<>();
        if (bill.getBillDetails() != null) {
            detailDTOs = bill.getBillDetails().stream()
                    .map(detail -> {
                        SimpleProductDetailDTO productDTO = null;
                        if (detail.getProductDetail() != null) {
                            productDTO = SimpleProductDetailDTO.builder()
                                    .id(detail.getProductDetail().getId())
                                    .productName((detail.getProductDetail().getProduct() != null) ? detail.getProductDetail().getProduct().getName() : "N/A")
                                    .colorName((detail.getProductDetail().getColor() != null) ? detail.getProductDetail().getColor().getName() : "N/A")
                                    .sizeName((detail.getProductDetail().getSize() != null) ? detail.getProductDetail().getSize().getName() : "N/A")
                                    .code((detail.getProductDetail() != null) ? detail.getProductDetail().getCode() : "N/A")
                                    .build();
                        }

                        return BillDetailResponseDTO.builder()
                                .id(detail.getId())
                                .productDetail(productDTO)
                                .quantity(detail.getQuantity())
                                .priceAtPurchase((detail.getPriceAtPurchase() != null) ? detail.getPriceAtPurchase() : BigDecimal.ZERO)
                                .status(detail.getStatus())
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        // --- (Logic convert Customer, Staff, Payment giữ nguyên) ---
        SimpleCustomerDTO customerDTO = null;
        if (bill.getCustomer() != null) {
            customerDTO = SimpleCustomerDTO.builder()
                    .id(bill.getCustomer().getId())
                    .name(bill.getCustomer().getName())
                    .phone(bill.getCustomer().getPhone())
                    .build();
        }
        SimpleStaffDTO staffDTO = null;
        if (bill.getStaff() != null) {
            staffDTO = SimpleStaffDTO.builder()
                    .id(bill.getStaff().getId())
                    .name(bill.getStaff().getName())
                    .build();
        }
        SimplePaymentMethodDTO paymentDTO = null;
        if (bill.getPaymentMethod() != null) {
            paymentDTO = SimplePaymentMethodDTO.builder()
                    .id(bill.getPaymentMethod().getId())
                    .name(bill.getPaymentMethod().getName())
                    .build();
        }

        // === THÊM LOGIC CONVERT BILL HISTORY ===
        List<BillHistoryResponseDTO> historyDTOs = new ArrayList<>();
        if (bill.getBillHistories() != null) {
            historyDTOs = bill.getBillHistories().stream()
                    .map(BillHistoryResponseDTO::fromEntity)
                    .sorted(Comparator.comparing(BillHistoryResponseDTO::getUpdateDate).reversed()) // Sắp xếp mới nhất
                    .collect(Collectors.toList());
        }
        // ======================================

        return BillResponseDTO.builder()
                .id(bill.getId())
                .code(bill.getCode())
                .customer(customerDTO)
                .staff(staffDTO)
                .paymentMethod(paymentDTO)
                .billDetails(detailDTOs)
                .billHistory(historyDTOs) // <-- Thêm vào DTO
                .createDate(bill.getCreateDate())
                .grandTotal(bill.getGrandTotal() != null ? bill.getGrandTotal() : BigDecimal.ZERO)
                .subTotal(bill.getSubTotal() != null ? bill.getSubTotal() : BigDecimal.ZERO)
                .discountValue(bill.getDiscountValue() != null ? bill.getDiscountValue() : BigDecimal.ZERO)
                .shippingFee(bill.getShippingFee() != null ? bill.getShippingFee() : BigDecimal.ZERO)
                .consigneeName(bill.getConsigneeName())
                .email(bill.getEmail())
                .phoneNumber(bill.getPhoneNumber())
                .shippingAddress(bill.getShippingAddress())
                .status(bill.getStatus())
                .build();
    }
    // (Hàm convertToBillSummaryDTO giữ nguyên - vì BillSummaryDTO đã đúng)
    private BillSummaryDTO convertToBillSummaryDTO(Bill bill) {
        if (bill == null) {
            return null;
        }
        return BillSummaryDTO.fromEntity(bill);
    }

    @PostMapping
    public ResponseEntity<BillResponseDTO> createBill(@RequestBody BillRequestDTO billRequestDTO) {
        Bill createdBill = billService.createBill(billRequestDTO);
        BillResponseDTO responseDTO = convertToBillResponseDTO(createdBill);
        return ResponseEntity.ok(responseDTO);
    }

    // === SỬA ĐỔI HÀM NÀY ===
    @GetMapping
    public ResponseEntity<Page<BillSummaryDTO>> getAllBills(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "all") String status, // Nhận 'all' hoặc '0', '1', '2'
            @RequestParam(required = false) String search) { // Thêm search param

        Sort sort = sortDirection.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // Chuyển 'all' thành null, và '0'/'1'/'2' thành Integer
        Integer statusFilter = "all".equalsIgnoreCase(status) ? null : Integer.parseInt(status);

        // Gọi service với các tham số mới
        Page<Bill> billPage = billService.getAllBills(statusFilter, search, pageable);

        Page<BillSummaryDTO> dtoPage = billPage.map(BillSummaryDTO::fromEntity);
        return ResponseEntity.ok(dtoPage);
    }

    // (Các hàm còn lại giữ nguyên)

    @GetMapping("/{id}")
    public ResponseEntity<BillResponseDTO> getBillById(@PathVariable Integer id) {
        Bill bill = billService.getBillWithDetails(id);
        if (bill == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToBillResponseDTO(bill));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<BillResponseDTO> getBillByCode(@PathVariable String code) {
        Bill bill = billService.getBillByCode(code);
        if (bill == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToBillResponseDTO(bill));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BillResponseDTO> updateBill(@PathVariable Integer id, @RequestBody Bill bill) {
        bill.setId(id);
        Bill updatedBill = billService.updateBill(bill);
        Bill fullBill = billService.getBillWithDetails(updatedBill.getId());
        return ResponseEntity.ok(convertToBillResponseDTO(fullBill));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<BillResponseDTO> updateBillStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, Integer> statusUpdate) {

        Integer newStatus = statusUpdate.get("status");
        Bill updatedBill = billService.updateBillStatus(id, newStatus);
        Bill fullBill = billService.getBillWithDetails(updatedBill.getId());
        return ResponseEntity.ok(convertToBillResponseDTO(fullBill));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBill(@PathVariable Integer id) {
        billService.deleteBill(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<BillSummaryDTO>> getBillsByCustomer(@PathVariable Integer customerId) {
        List<Bill> bills = billService.getBillsByCustomerId(customerId);
        List<BillSummaryDTO> dtos = bills.stream()
                .map(BillSummaryDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<BillSummaryDTO>> getBillsByStatus(@PathVariable Integer status) {
        List<Bill> bills = billService.getBillsByStatus(status);
        List<BillSummaryDTO> dtos = bills.stream()
                .map(BillSummaryDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<BillSummaryDTO>> getBillsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        List<Bill> bills = billService.getBillsByDateRange(startDate, endDate);
        List<BillSummaryDTO> dtos = bills.stream()
                .map(BillSummaryDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/revenue/stats")
    public ResponseEntity<Map<String, BigDecimal>> getRevenueStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        Map<String, BigDecimal> stats = billService.getRevenueStatistics(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<BillSummaryDTO>> getBillsByStaff(@PathVariable Integer staffId) {
        List<Bill> bills = billService.getBillsByStaffId(staffId);
        List<BillSummaryDTO> dtos = bills.stream()
                .map(BillSummaryDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}/with-details")
    public ResponseEntity<BillResponseDTO> getBillWithDetails(@PathVariable Integer id) {
        Bill bill = billService.getBillWithDetails(id);
        if (bill == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToBillResponseDTO(bill));
    }
}