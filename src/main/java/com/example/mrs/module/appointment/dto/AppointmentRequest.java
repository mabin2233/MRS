package com.example.mrs.module.appointment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AppointmentRequest {
    @NotNull private Long memberId;
    @NotNull private Long petId;
    @NotNull private Long serviceId;
    @NotNull private LocalDate apptDate;
    @NotBlank private String apptTime;
    private String remark;
}
