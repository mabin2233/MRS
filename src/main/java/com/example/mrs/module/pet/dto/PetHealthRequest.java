package com.example.mrs.module.pet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PetHealthRequest {

    @NotNull(message = "宠物ID不能为空")
    private Long petId;

    @NotBlank(message = "记录类型不能为空")
    private String recordType;

    @NotNull(message = "日期不能为空")
    private LocalDate recordDate;

    private String description;
}
