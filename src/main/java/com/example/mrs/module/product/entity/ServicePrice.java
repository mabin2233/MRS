package com.example.mrs.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("service_price")
public class ServicePrice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long serviceId;
    private Integer memberLevel;
    private BigDecimal price;
}
