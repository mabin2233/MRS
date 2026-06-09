package com.example.mrs.module.member.dto;

import lombok.Data;

@Data
public class MemberUpdateRequest {
    private String name;
    private String avatar;
    private String gender;
    private Integer status;
}
