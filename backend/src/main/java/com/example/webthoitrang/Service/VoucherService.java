package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Voucher;
import com.example.webthoitrang.Repository.VoucherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VoucherService {
    private final VoucherRepository repo;

    public VoucherService(VoucherRepository repo) {
        this.repo = repo;
    }

    public List<Voucher> getAll() {
        return repo.findAll();
    }

    public Voucher getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Voucher save(Voucher v) {
        return repo.save(v);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }
}
