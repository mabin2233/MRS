package com.example.mrs.module.boarding.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("boarding")
public class Boarding {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId;
    private Long petId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private LocalDate actualCheckOut;
    private BigDecimal dailyRate;
    private BigDecimal totalAmount;
    private String status;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
