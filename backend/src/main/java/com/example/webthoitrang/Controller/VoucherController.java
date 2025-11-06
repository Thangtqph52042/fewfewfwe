package com.example.webthoitrang.Controller;


import com.example.webthoitrang.Entity.Voucher;
import com.example.webthoitrang.Service.VoucherService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/voucher")
@CrossOrigin(origins = "http://localhost:5173") // cho phép Vue truy cập
public class VoucherController {
    private final VoucherService service;

    public VoucherController(VoucherService service) {
        this.service = service;
    }

    @GetMapping()
    public List<Voucher> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Voucher getOne(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    public Voucher add(@RequestBody Voucher voucher) {
        // Tự động nhận các trường mới (quantity, limitPerCustomer...)
        // và gán usageCount = 0 (nhờ @Builder.Default trong Entity)
        return service.save(voucher);
    }

    @PutMapping("/{id}")
    public Voucher update(@PathVariable Integer id, @RequestBody Voucher voucher) {
        voucher.setId(id);
        // Tự động nhận các trường mới
        return service.save(voucher);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}