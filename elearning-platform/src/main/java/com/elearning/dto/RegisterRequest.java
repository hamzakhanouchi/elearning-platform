package com.elearning.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String email;  // ← Conserver ce champ
    private String password;
}