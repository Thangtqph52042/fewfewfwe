package com.example.webthoitrang.DTO.Response;

import com.example.webthoitrang.Entity.ProductDetail;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SimpleProductDetailDTO {
    private Integer id;
    private String productName;
    private String colorName;
    private String sizeName;
    private String code;

    public static SimpleProductDetailDTO fromEntity(ProductDetail pd) {
        if (pd == null) return null;
        return SimpleProductDetailDTO.builder()
                .id(pd.getId())
                .code(pd.getCode())
                .productName(pd.getProduct() != null ? pd.getProduct().getName() : null)
                .colorName(pd.getColor() != null ? pd.getColor().getName() : null)
                .sizeName(pd.getSize() != null ? pd.getSize().getName() : null)
                .build();
    }
}
