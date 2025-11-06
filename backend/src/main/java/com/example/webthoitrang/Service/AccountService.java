package com.example.webthoitrang.Service;
import com.example.webthoitrang.Entity.Account;
import com.example.webthoitrang.Repository.AccountRepository;
import com.example.webthoitrang.Service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;


    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    public Account getById(Integer id) {
        return accountRepository.findById(id).orElse(null);
    }

    public Account create(Account account) {
        return accountRepository.save(account);
    }

    public Account update(Integer id, Account account) {
        account.setId(id);
        return accountRepository.save(account);
    }

    public void delete(Integer id) {
        accountRepository.deleteById(id);
    }
}

