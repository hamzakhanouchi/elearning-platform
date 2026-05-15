package com.elearning.dto;

import lombok.Data;

/**
 * DTO pour la création/modification d'un cours.
 *
 * Sépare les données d'entrée (requête HTTP) de l'entité JPA.
 * SANS SPRING : on lirait request.getParameter("title"), etc.
 * AVEC SPRING MVC : @RequestBody CourseDTO → désérialisé automatiquement par Jackson.
 */
@Data
public class CourseDTO {
    private String title;
    private String description;
    private Integer duration;
}