package com.example.webthoitrang.Controller;
import com.example.webthoitrang.Entity.Account;
import com.example.webthoitrang.Repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.webthoitrang.DTO.Request.LoginRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Optional;
@RestController
@RequestMapping("/api/account")
@CrossOrigin(origins = "http://localhost:5173")
public class AccountController {
    @Autowired
    private AccountRepository accountRepository;
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        // 1. Tìm tài khoản theo username
        Optional<Account> accountOptional = accountRepository.findByUserName(loginRequest.getUsername());

        // 2. Kiểm tra tài khoản tồn tại
        if (accountOptional.isEmpty()) {
            // Trả về 401 Unauthorized (ẩn thông tin, không nên nói rõ là "sai username")
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sai tên đăng nhập hoặc mật khẩu.");
        }

        Account account = accountOptional.get();

        // 3. Kiểm tra mật khẩu (Cảnh báo: đang dùng plain text)
        if (!loginRequest.getPassword().equals(account.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sai tên đăng nhập hoặc mật khẩu.");
        }

        // 4. Kiểm tra RoleId (theo yêu cầu của bạn)
        Integer roleId = account.getRoleId(); // Giả sử hàm getRoleId() tồn tại
        if (roleId == null || (roleId != 1 && roleId != 2)) {
            // Trả về 403 Forbidden (Không có quyền)
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Tài khoản của bạn không có quyền đăng nhập vào trang quản trị.");
        }

        // 5. Đăng nhập thành công
        // (Trong tương lai, bạn nên trả về JWT Token ở đây thay vì toàn bộ object Account)
        return ResponseEntity.ok(account);
    }
    // Lấy toàn bộ danh sách tài khoản
    @GetMapping()
    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    // Lấy 1 tài khoản theo id
    @GetMapping("/{id}")
    public Account getOne(@PathVariable Integer id) {
        return accountRepository.findById(id).orElse(null);
    }

    // Tạo mới tài khoản
    @PostMapping
    public Account create(@RequestBody Account account) {
        return accountRepository.save(account);
    }

    // Cập nhật tài khoản
    @PutMapping("/{id}")
    public Account update(@PathVariable Integer id, @RequestBody Account account) {
        account.setId(id);
        return accountRepository.save(account);
    }

    // Xóa tài khoản
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        accountRepository.deleteById(id);
    }
}
