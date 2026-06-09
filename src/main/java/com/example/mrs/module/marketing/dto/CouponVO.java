package com.example.mrs.module.marketing.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponVO {
    private Long id;
    private String name;
    private String type;
    private String typeName;
    private BigDecimal threshold;
    private BigDecimal discountValue;
    private Integer totalCount;
    private Integer usedCount;
    private Integer validDays;
    private Integer status;
    private LocalDateTime createTime;
}
