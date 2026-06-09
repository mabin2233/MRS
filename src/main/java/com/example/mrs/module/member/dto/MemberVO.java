package com.example.mrs.module.member.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MemberVO {
    private Long id;
    private String cardNo;
    private String name;
    private String phone;
    private String avatar;
    private String gender;
    private Integer level;
    private String levelName;
    private BigDecimal totalSpent;
    private Integer points;
    private BigDecimal balance;
    private Integer status;
    private LocalDateTime createTime;
}
