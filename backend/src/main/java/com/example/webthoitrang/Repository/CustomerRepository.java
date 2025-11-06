package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    List<Customer> findByPhoneContainingOrNameContainingIgnoreCase(String phoneQuery, String nameQuery);

}