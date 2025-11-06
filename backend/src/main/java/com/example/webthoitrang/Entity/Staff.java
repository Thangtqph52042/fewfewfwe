package com.example.webthoitrang.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate; // <-- Đổi import
// import java.util.Date; // <-- Bỏ import này

@Entity
@Getter // <-- Bỏ @Data, dùng @Getter
@Setter // <-- Bỏ @Data, dùng @Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "Staff")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "Code", insertable = false, updatable = false)
    private String code;

    // Sửa @OneToOne thành @ManyToOne và thêm @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accountId", referencedColumnName = "id")
    @JsonIgnore
    private Account account;

    @Column(name = "accountId", insertable = false, updatable = false)
    private Integer accountId;
    
    @Column(name = "Name", nullable = false)
    private String name;
    
    @Column(name = "PhoneNumber")
    private String phoneNumber;

    @Column(name = "Email")
    private String email;

    @Column(name = "Gender")
    private Boolean gender;

    // Đổi sang dùng LocalDate
    @Column(name = "BirthDate")
    private LocalDate birthDate; // <-- Đổi kiểu dữ liệu (bỏ @Temporal)
}