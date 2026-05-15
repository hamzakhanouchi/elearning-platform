package com.elearning.dto;

import lombok.Data;

/**
 * DTO pour la requête de connexion.
 *
 * SANS SPRING :
 * String username = request.getParameter("username");
 * String password = request.getParameter("password");
 * // Vérification manuelle en base, comparaison mot de passe, création session
 * HttpSession session = request.getSession();
 * session.setAttribute("currentUser", user);
 * response.sendRedirect("/dashboard");
 *
 * AVEC SPRING SECURITY + JWT :
 * - AuthenticationManager vérifie les credentials automatiquement
 * - PasswordEncoder compare les mots de passe BCrypt
 * - On retourne un JWT token stateless (pas de session serveur)
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}