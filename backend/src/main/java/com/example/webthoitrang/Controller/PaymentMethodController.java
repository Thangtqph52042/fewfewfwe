package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.PaymentMethod;
import com.example.webthoitrang.Service.PaymentMethodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payment-methods")
@CrossOrigin(origins = "http://localhost:5173") // Cho phép frontend Vue truy cập
public class PaymentMethodController {

    @Autowired
    private PaymentMethodService paymentMethodService;

    @GetMapping
    public ResponseEntity<List<PaymentMethod>> getAllPaymentMethods(@RequestParam(required = false) Integer status) {
        List<PaymentMethod> methods;
        if (status != null) {
            methods = paymentMethodService.findByStatus(status); // Sử dụng phương thức mới trong Service
        } else {
            methods = paymentMethodService.getAll();
        }
        return ResponseEntity.ok(methods);
    }

     @GetMapping("/{id}")
     public ResponseEntity<PaymentMethod> getPaymentMethodById(@PathVariable Integer id) {
         Optional<PaymentMethod> methodOpt = paymentMethodService.findById(id);
         return methodOpt.map(ResponseEntity::ok)
                       .orElseGet(() -> ResponseEntity.notFound().build());
     }

    // --- Các endpoint CRUD khác (POST, PUT, DELETE) nếu cần ---
    /*
    @PostMapping
    public ResponseEntity<PaymentMethod> createPaymentMethod(@RequestBody PaymentMethod paymentMethod) {
        PaymentMethod savedMethod = paymentMethodService.save(paymentMethod);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedMethod);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentMethod> updatePaymentMethod(@PathVariable Integer id, @RequestBody PaymentMethod paymentMethod) {
        Optional<PaymentMethod> existingMethodOpt = paymentMethodService.findById(id);
        if (existingMethodOpt.isPresent()) {
            paymentMethod.setId(id); // Đảm bảo đúng ID
            PaymentMethod updatedMethod = paymentMethodService.save(paymentMethod);
            return ResponseEntity.ok(updatedMethod);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaymentMethod(@PathVariable Integer id) {
         Optional<PaymentMethod> existingMethodOpt = paymentMethodService.findById(id);
         if (existingMethodOpt.isPresent()) {
             paymentMethodService.delete(id);
             return ResponseEntity.noContent().build();
         } else {
              return ResponseEntity.notFound().build();
         }
    }
    */
}
