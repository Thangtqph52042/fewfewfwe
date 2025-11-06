package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Customer;
import com.example.webthoitrang.Repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    @Autowired
    private CustomerRepository customerRepository;

    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    public Customer save(Customer staff) {
        return customerRepository.save(staff);
    }

    public void delete(Integer id) {
        customerRepository.deleteById(id);
    }

    public Customer getById(Integer id) {
        return customerRepository.findById(id).orElse(null);
    }
}
