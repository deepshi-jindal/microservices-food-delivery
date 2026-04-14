package com.fooddelivery.user.dto;

import lombok.Data;

@Data
public class UpdateUserRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private String role;
    private String status;
}
