package com.student.dto;

import lombok.Data;

@Data
public class LoginVO {
    private Long userId;
    private String username;
    private String role;
    private String token;
    private Long relatedId;
    private String name;
}
