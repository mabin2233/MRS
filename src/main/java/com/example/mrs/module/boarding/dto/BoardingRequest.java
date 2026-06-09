package com.example.mrs.module.boarding.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BoardingRequest {

    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    @NotNull(message = "宠物ID不能为空")
    private Long petId;

    @NotNull(message = "入住日期不能为空")
    private LocalDate checkInDate;

    @NotNull(message = "预计离店日期不能为空")
    private LocalDate checkOutDate;

    @NotNull(message = "每日费用不能为空")
    private BigDecimal dailyRate;

    private String remark;
}
