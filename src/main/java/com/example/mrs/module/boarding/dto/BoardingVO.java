package com.example.mrs.module.boarding.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BoardingVO {
    private Long id;
    private Long memberId;
    private String memberName;
    private String memberPhone;
    private Long petId;
    private String petName;
    private String petBreed;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private LocalDate actualCheckOut;
    private BigDecimal dailyRate;
    private Long days;
    private BigDecimal totalAmount;
    private String status;
    private String statusName;
    private String remark;
    private LocalDateTime createTime;
}
