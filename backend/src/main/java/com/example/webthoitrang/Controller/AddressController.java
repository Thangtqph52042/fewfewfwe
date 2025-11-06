package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Address;
import com.example.webthoitrang.Repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
@CrossOrigin(origins = "http://localhost:5173")
public class AddressController {
    @Autowired
    private AddressRepository addressRepository;

    // Lấy danh sách địa chỉ
    @GetMapping()
    public List<Address> getAll() {
        return addressRepository.findAll();
    }

    // Lấy 1 địa chỉ theo id
    @GetMapping("/{id}")
    public Address getOne(@PathVariable Integer id) {
        return addressRepository.findById(id).orElse(null);
    }

    // Tạo mới địa chỉ
    @PostMapping
    public Address create(@RequestBody Address address) {
        return addressRepository.save(address);
    }

    // Cập nhật địa chỉ
    @PutMapping("/{id}")
    public Address update(@PathVariable Integer id, @RequestBody Address address) {
        address.setId(id);
        return addressRepository.save(address);
    }

    // Xóa địa chỉ
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        addressRepository.deleteById(id);
    }
}
