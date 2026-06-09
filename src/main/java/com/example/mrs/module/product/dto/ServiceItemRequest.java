package com.example.mrs.module.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ServiceItemRequest {
    @NotBlank private String name;
    @NotNull private BigDecimal price;
    private Integer duration;
    private String description;
    private Integer status;
}
