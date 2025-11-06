package com.example.webthoitrang.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "Product")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Code", insertable = false, updatable = false)
    private String code;

    @Column(name = "Name", nullable = false, length = 255)
    private String name;

    @Column(name = "ImageUrl")
    private String imageUrl;

    @Column(name = "Description", nullable = false, length = 500)
    private String description;

    @ManyToOne
    @JoinColumn(name = "BrandId")
    private Brand brand;

    @ManyToOne
    @JoinColumn(name = "CategoryId")
    private Category category;
    @OneToMany(mappedBy = "product")
    @JsonIgnore
    private Set<ProductDetail> productDetails = new LinkedHashSet<>();
    @ManyToOne
    @JoinColumn(name = "MaterialId")
    private Material material;

    @Column(name = "Status", columnDefinition = "INT DEFAULT 1")
    private Integer status = 1;

    @Transient
    private Integer quantity;

    @Transient
    private Map<String, BigDecimal> prices;
    @Transient
    private Set<String> sizes;

    @Transient
    private Set<String> colors;

    @Transient
    private Date createdAt;

}
