package com.example.webthoitrang.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime; // <-- Đổi sang dùng
import java.util.List;
            
@Entity
@Table(name = "Account")
@Getter // <-- THAY @Data
@Setter // <-- THAY @Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Code", insertable = false, updatable = false)
    private String code;

    @Column(name = "UserName", unique = true, nullable = false, length = 50)
    private String userName;

    // Tên cột trong SQL có ngoặc vuông, nên chỉ định rõ
    @Column(name = "[Password]", nullable = false, length = 255)
    private String password;

    // Bỏ unique = true
    @Column(name = "FullName", nullable = false, length = 50)
    private String fullName;

    // Đổi sang LocalDateTime
    @Column(name = "CreateDate", updatable = false)
    private LocalDateTime createDate;

    // Đổi sang LocalDateTime
    @Column(name = "UpdateDate")
    private LocalDateTime updateDate;

    @ManyToOne(fetch = FetchType.EAGER) 
    @JoinColumn(name = "RoleId")
    // @JsonIgnore
    private Role role;

    @Column(name = "RoleId", insertable = false, updatable = false)
    private Integer roleId;

    @Column(name = "Status")
    private Integer status;
    
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JsonIgnore
    @OneToMany(mappedBy = "account", fetch = FetchType.LAZY)
    private List<Staff> staffList;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JsonIgnore
    @OneToOne(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Customer customer;

    @PrePersist
    protected void onCreate() {
        createDate = LocalDateTime.now(); // <-- Sửa
        updateDate = LocalDateTime.now(); // <-- Sửa
        if (status == null) {
            status = 1;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateDate = LocalDateTime.now(); // <-- Sửa
    }
}