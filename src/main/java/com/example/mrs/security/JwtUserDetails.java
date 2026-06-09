package com.example.mrs.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JwtUserDetails {
    private Long userId;
    private String username;
}
