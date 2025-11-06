package com.example.webthoitrang.Service;

import com.example.webthoitrang.DTO.Request.BillRequestDTO;
import com.example.webthoitrang.Entity.*;
import com.example.webthoitrang.Repository.*;
import jakarta.persistence.criteria.Join; // Quan trọng
import jakarta.persistence.criteria.Predicate; // Quan trọng
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification; // Quan trọng
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BillService {

    @Autowired
    private BillRepository repo;

    // (Các repo khác)
    @Autowired
    private BillDetailRepository billDetailRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private PaymentMethodRepository paymentMethodRepository;
    @Autowired
    private ProductDetailRepository productDetailRepository;
    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private BillVoucherRepository billVoucherRepository;


    // === HÀM ĐÃ ĐƯỢC CẬP NHẬT ĐỂ NHẬN 3 THAM SỐ ===
    public Page<Bill> getAllBills(Integer status, String search, Pageable pageable) {

        // Specification là cách để xây dựng truy vấn động
        Specification<Bill> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Lọc theo STATUS (nếu status có giá trị)
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            // 2. Lọc theo SEARCH (nếu search có giá trị)
            if (search != null && !search.trim().isEmpty()) {
                String searchLike = "%" + search.toLowerCase() + "%";

                // Join với bảng Customer và Staff
                Join<Bill, Customer> customerJoin = root.join("customer", jakarta.persistence.criteria.JoinType.LEFT);
                Join<Bill, Staff> staffJoin = root.join("staff", jakarta.persistence.criteria.JoinType.LEFT);

                // Tạo các điều kiện OR
                Predicate searchPredicate = cb.or(
                        cb.like(cb.lower(root.get("code")), searchLike),
                        cb.like(cb.lower(customerJoin.get("name")), searchLike),
                        cb.like(cb.lower(root.get("phoneNumber")), searchLike),
                        cb.like(cb.lower(staffJoin.get("name")), searchLike)
                );

                // Xử lý tìm kiếm "tại quầy" / "online"
                if ("tại quầy".contains(search.toLowerCase())) {
                    predicates.add(cb.or(searchPredicate, cb.equal(root.get("orderType"), 0)));
                } else if ("online".contains(search.toLowerCase())) {
                    predicates.add(cb.or(searchPredicate, cb.equal(root.get("orderType"), 1)));
                } else {
                    predicates.add(searchPredicate);
                }
            }

            // Kết hợp tất cả điều kiện
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // repo.findAll(spec, pageable) sẽ chạy truy vấn động
        return repo.findAll(spec, pageable);
    }

    public Bill getBillById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Bill getBillByCode(String code) {

        return repo.findByCode(code);
    }

    @Transactional
    public Bill createBill(BillRequestDTO billRequestDTO) {
        Bill bill = new Bill();

        String newBillCode = generateBillCode();
        bill.setCode(newBillCode);

        if (billRequestDTO.getCustomer() != null && billRequestDTO.getCustomer().getId() != null) {
            Customer customer = customerRepository.findById(billRequestDTO.getCustomer().getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng với ID: " + billRequestDTO.getCustomer().getId()));
            bill.setCustomer(customer);
        } else {
            throw new RuntimeException("Không thể tạo hóa đơn mà không có thông tin khách hàng.");
        }

        if (billRequestDTO.getStaff() != null && billRequestDTO.getStaff().getId() != null) {
            Staff staff = staffRepository.findById(billRequestDTO.getStaff().getId()).orElse(null);
            bill.setStaff(staff);
        }

        if (billRequestDTO.getPaymentMethod() != null && billRequestDTO.getPaymentMethod().getId() != null) {
            PaymentMethod paymentMethod = paymentMethodRepository.findById(billRequestDTO.getPaymentMethod().getId()).orElse(null);
            bill.setPaymentMethod(paymentMethod);
        }

        bill.setGrandTotal(BigDecimal.valueOf(billRequestDTO.getGrandTotal()));
        bill.setSubTotal(BigDecimal.valueOf(billRequestDTO.getSubTotal()));
        bill.setDiscountValue(BigDecimal.valueOf(billRequestDTO.getDiscountValue()));
        bill.setShippingFee(BigDecimal.valueOf(billRequestDTO.getShippingFee()));
        bill.setConsigneeName(billRequestDTO.getConsigneeName());
        bill.setEmail(billRequestDTO.getEmail());
        bill.setPhoneNumber(billRequestDTO.getPhoneNumber());
        bill.setShippingAddress(billRequestDTO.getShippingAddress());

        Integer orderType = billRequestDTO.getOrderType();
        bill.setOrderType(orderType);

        if (orderType != null && orderType == 0) {
            bill.setStatus(2);
        } else {
            bill.setStatus(1);
        }

        bill.setCreateDate(LocalDateTime.now());
        bill.setUpdateDate(LocalDateTime.now());

        Bill savedBill = repo.save(bill);

        List<BillDetail> billDetails = new ArrayList<>();
        if (billRequestDTO.getBillDetails() != null) {
            for (var detailDTO : billRequestDTO.getBillDetails()) {
                BillDetail billDetail = new BillDetail();
                billDetail.setBill(savedBill);

                if (detailDTO.getProductDetail() != null && detailDTO.getProductDetail().getId() != null) {
                    ProductDetail pd = productDetailRepository.findById(detailDTO.getProductDetail().getId()).orElse(null);

                    if (pd != null) {
                        billDetail.setProductDetail(pd);

                        try {
                            int currentStock = pd.getQuantity();
                            int purchasedQuantity = detailDTO.getQuantity();
                            if (purchasedQuantity > currentStock) {
                                throw new RuntimeException("Sản phẩm " + pd.getCode() + " không đủ hàng.");
                            }
                            int newStock = currentStock - purchasedQuantity;
                            pd.setQuantity(newStock);
                            productDetailRepository.save(pd);
                        } catch (Exception e) {
                            System.err.println("Lỗi khi cập nhật tồn kho cho ProductDetail ID: " + pd.getId() + " - " + e.getMessage());
                            throw new RuntimeException("Lỗi cập nhật tồn kho: " + e.getMessage(), e);
                        }
                    }
                }

                billDetail.setQuantity(detailDTO.getQuantity());
                billDetail.setPriceAtPurchase(BigDecimal.valueOf(detailDTO.getPriceAtPurchase()));
                billDetail.setStatus(1);

                billDetails.add(billDetail);
            }
            billDetailRepository.saveAll(billDetails);
        }

        if (billRequestDTO.getVoucherId() != null) {
            Integer voucherId = billRequestDTO.getVoucherId();
            Customer currentCustomer = savedBill.getCustomer();

            Voucher voucher = voucherRepository.findById(voucherId)
                    .orElseThrow(() -> new RuntimeException("Voucher ID " + voucherId + " không hợp lệ."));

            if (voucher.getQuantity() != null) {
                int currentUsage = (voucher.getUsageCount() == null) ? 0 : voucher.getUsageCount();
                if (currentUsage >= voucher.getQuantity()) {
                    throw new RuntimeException("Voucher " + voucher.getCode() + " đã hết lượt sử dụng.");
                }
            }

            if (currentCustomer.getId() != 1) {
                int customerUsageCount = billVoucherRepository.countByVoucherIdAndBillCustomerId(voucherId, currentCustomer.getId());
                if (customerUsageCount >= voucher.getLimitPerCustomer()) {
                    throw new RuntimeException("Bạn đã sử dụng voucher " + voucher.getCode() + " tối đa số lần cho phép.");
                }
            }

            int newUsageCount = (voucher.getUsageCount() == null ? 0 : voucher.getUsageCount()) + 1;
            voucher.setUsageCount(newUsageCount);
            voucherRepository.save(voucher);

            BillVoucher billVoucher = new BillVoucher();
            billVoucher.setBill(savedBill);
            billVoucher.setVoucher(voucher);
            billVoucher.setDiscountValue(bill.getDiscountValue());
            billVoucherRepository.save(billVoucher);
        }

        savedBill.setBillDetails(billDetails);
        return savedBill;
    }

    private String generateBillCode() {
        Bill latestBill = repo.findTopByOrderByIdDesc();

        if (latestBill == null) {
            return "BILL0001";
        } else {
            String latestCode = latestBill.getCode();
            if (latestCode != null && latestCode.startsWith("BILL")) {
                try {
                    int lastNumber = Integer.parseInt(latestCode.substring(4));
                    int newNumber = lastNumber + 1;
                    return String.format("BILL%04d", newNumber);
                } catch (NumberFormatException e) {
                    return String.format("BILL%04d", latestBill.getId() + 1);
                }
            } else {
                return String.format("BILL%04d", latestBill.getId() + 1);
            }
        }
    }

    public Bill updateBill(Bill bill) {
        return repo.save(bill);
    }

    public Bill updateBillStatus(Integer id, Integer status) {
        Bill bill = getBillById(id);
        if (bill != null) {
            bill.setStatus(status);
            bill.setUpdateDate(LocalDateTime.now());
            return repo.save(bill);
        }
        return null;
    }

    public void deleteBill(Integer id) {
        repo.deleteById(id);
    }

    public List<Bill> getBillsByCustomerId(Integer customerId) {
        return repo.findByCustomer_Id(customerId);
    }

    public List<Bill> getBillsByStatus(Integer status) {
        return repo.findByStatus(status);
    }

    public List<Bill> getBillsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return repo.findByCreateDateBetween(startDate, endDate);
    }

    public Map<String, BigDecimal> getRevenueStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        return null;
    }

    public List<Bill> getBillsByStaffId(Integer staffId) {
        return repo.findByStaff_Id(staffId);
    }

    @Transactional
    public Bill getBillWithDetails(Integer id) {
        Bill bill = getBillById(id);
        if (bill != null) {
            if (bill.getBillDetails() != null) {
                bill.getBillDetails().size();
            }
            if (bill.getCustomer() != null) {
                bill.getCustomer().getName();
            }
            if (bill.getStaff() != null) {
                bill.getStaff().getName();
            }
            if (bill.getPaymentMethod() != null) {
                bill.getPaymentMethod().getName();
            }
        }
        return bill;
    }
}