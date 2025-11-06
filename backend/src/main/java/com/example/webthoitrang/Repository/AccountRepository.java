package com.example.webthoitrang.Repository;

import com.example.webthoitrang.Entity.Account;
import com.example.webthoitrang.Entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface AccountRepository extends JpaRepository<Account, Integer> {

    List<Account> findByFullNameContainingIgnoreCase(String keyword);

    // Phương thức dùng cho login (đã thêm ở lần trước)
    Optional<Account> findByUserName(String userName);
}
