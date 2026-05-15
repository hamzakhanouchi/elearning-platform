package com.elearning.dto;

import lombok.Data;

/**
 * DTO pour la création d'un compte formateur par l'admin.
 */
@Data
public class TrainerRequest {
    private String username;
    private String email;
    private String password;
}