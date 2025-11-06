package com.example.webthoitrang.Entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;   
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Address")
@Data   
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "CustomerId", nullable = false)
    @JsonIgnore 
    private Customer customer;

    @Column(name = "Province", length = 100)
    private String province; // Tỉnh/Thành phố

    @Column(name = "District", length = 100)
    private String district; // Quận/Huyện

    @Column(name = "Ward", length = 100)
    private String ward; // Phường/Xã

    @Column(name = "IsDefault", columnDefinition = "BIT DEFAULT 0")
    private Boolean isDefault = false; 

}
