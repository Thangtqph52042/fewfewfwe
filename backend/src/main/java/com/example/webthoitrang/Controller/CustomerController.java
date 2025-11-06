// File: src/main/java/com/example/webthoitrang/Controller/CustomerController.java
package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Address;        
import com.example.webthoitrang.Entity.Customer;
import com.example.webthoitrang.Repository.AddressRepository; 
import com.example.webthoitrang.Repository.CustomerRepository;
import jakarta.transaction.Transactional; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;           
import org.springframework.http.ResponseEntity;     
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList; 
import java.util.HashMap;   
import java.util.List;
import java.util.Map;       
import java.util.Optional;    


@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:5173")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AddressRepository addressRepository; // Vẫn cần cái này

    // Hàm getAll giữ nguyên
    @GetMapping()
    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    // SỬA HÀM TÌM KIẾM
    @GetMapping("/search")
    // Trả về List<Map> thay vì List<Customer> để thêm địa chỉ mặc định
    public List<Map<String, Object>> searchCustomers(@RequestParam("query") String query) {
        List<Customer> customers = customerRepository.findByPhoneContainingOrNameContainingIgnoreCase(query, query);
        List<Map<String, Object>> results = new ArrayList<>();

        for (Customer customer : customers) {
            Map<String, Object> customerMap = new HashMap<>();
            customerMap.put("id", customer.getId());
            customerMap.put("name", customer.getName());
            customerMap.put("phone", customer.getPhone());
            // --- Logic tìm địa chỉ mặc định ---
            String defaultAddress = null;
            // Cần truy vấn riêng để lấy địa chỉ (vì có thể LAZY và @JsonIgnore)
            List<Address> addresses = addressRepository.findByCustomerId(customer.getId()); // Giả sử có hàm này trong AddressRepo
            Optional<Address> defaultAddrOpt = addresses.stream()
                                                      .filter(addr -> Boolean.TRUE.equals(addr.getIsDefault()))
                                                      .findFirst();
            if (defaultAddrOpt.isPresent()) {
                defaultAddress = defaultAddrOpt.get().getWard(); // Lấy ward làm địa chỉ
            } else if (!addresses.isEmpty()) {
                defaultAddress = addresses.get(0).getWard(); // Lấy cái đầu tiên nếu không có mặc định
            }
            customerMap.put("address", defaultAddress);
            // --- Hết logic tìm địa chỉ ---
            customerMap.put("email", customer.getEmail());
            results.add(customerMap);
        }
        return results;
    }


    // SỬA HÀM THÊM MỚI
    @PostMapping
    @Transactional // Quan trọng: Đảm bảo cả Customer và Address cùng được lưu hoặc cùng lỗi
    // Nhận Map thay vì CustomerAddDTO
    public ResponseEntity<Map<String, Object>> add(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");
        String phone = payload.get("phone");
        String addressString = payload.get("address"); // Địa chỉ dạng string

        if (name == null || phone == null) {
            return ResponseEntity.badRequest().build(); // Báo lỗi nếu thiếu name/phone
        }

        // 1. Tạo và lưu Customer
        Customer newCustomer = new Customer();
        newCustomer.setName(name);
        newCustomer.setPhone(phone);
        newCustomer.setStatus(1);
        // (Set các trường mặc định khác nếu cần)
        Customer savedCustomer = customerRepository.save(newCustomer);
        // 2. Tạo và lưu Address (nếu có addressString)
        Address savedAddress = null;
        if (addressString != null && !addressString.isEmpty()) {
            savedAddress = new Address();
            savedAddress.setCustomer(savedCustomer);
            savedAddress.setWard(addressString); // Lưu vào cột Ward
            savedAddress.setIsDefault(true);
            addressRepository.save(savedAddress);
        }

        // 3. Trả về Map cho frontend (giống cấu trúc search)
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("id", savedCustomer.getId());
        responseMap.put("name", savedCustomer.getName());
        responseMap.put("phone", savedCustomer.getPhone());
        responseMap.put("address", (savedAddress != null) ? savedAddress.getWard() : null);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseMap);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable int id, @RequestBody Customer customer) {
        customer.setId(id);
        return customerRepository.save(customer);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) {
        customerRepository.deleteById(id);
    }
}