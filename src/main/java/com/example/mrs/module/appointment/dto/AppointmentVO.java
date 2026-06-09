package com.example.mrs.module.appointment.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AppointmentVO {
    private Long id;
    private Long memberId;
    private String memberName;
    private String memberPhone;
    private Long petId;
    private String petName;
    private Long serviceId;
    private String serviceName;
    private Integer serviceDuration;
    private LocalDate apptDate;
    private String apptTime;
    private String status;
    private String statusName;
    private String remark;
    private LocalDateTime createTime;
}
