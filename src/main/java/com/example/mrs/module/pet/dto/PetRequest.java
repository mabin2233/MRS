package com.example.mrs.module.pet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PetRequest {

    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    @NotBlank(message = "宠物名称不能为空")
    private String name;

    private String breed;
    private String gender;
    private LocalDate birthDate;
    private String color;
    private BigDecimal weight;
    private Integer neutered;
    private String photo;
    private String note;
}
