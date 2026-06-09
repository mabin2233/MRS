package com.example.mrs.module.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequest {
    @NotNull private Long categoryId;
    @NotBlank private String name;
    private String barcode;
    @NotNull private BigDecimal price;
    private BigDecimal costPrice;
    private Integer stock;
    private String unit;
    private String image;
    private Integer status;
}
