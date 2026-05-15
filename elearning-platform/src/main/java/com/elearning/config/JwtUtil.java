package com.elearning.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * =============================================
 * JWT UTILITY - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING (Authentification par Session) :
 * // Côté Servlet, après vérification du mot de passe :
 * HttpSession session = request.getSession();
 * session.setAttribute("currentUser", username);
 * session.setAttribute("role", role);
 * session.setMaxInactiveInterval(3600); // 1 heure
 *
 * // Dans chaque Servlet protégée :
 * HttpSession session = request.getSession(false);
 * if (session == null || session.getAttribute("currentUser") == null) {
 *     response.sendRedirect("/login");
 *     return;
 * }
 * String role = (String) session.getAttribute("role");
 * if (!role.equals("ADMIN")) { response.sendError(403); return; }
 *
 * Problèmes de l'approche session :
 * - État côté serveur (scalabilité difficile)
 * - Pas adapté aux API REST (stateless)
 * - CSRF possible si mal configuré
 *
 * AVEC JWT :
 * - Stateless : le token contient toutes les infos (username, rôle, expiration)
 * - Scalable : pas d'état serveur, compatible avec les microservices
 * - Sécurisé : signé avec HMAC-SHA256, tamper-proof
 * - Le client stocke le token (localStorage ou cookie HttpOnly)
 *
 * AVANTAGES SPRING :
 * - @Value injecte automatiquement la configuration depuis application.properties
 * - @Component : JwtUtil est géré par le conteneur IoC Spring (injection partout)
 * - Intégration propre avec Spring Security via OncePerRequestFilter
 */
@Component
public class JwtUtil {

    /**
     * Clé secrète injectée depuis application.properties.
     * SANS SPRING : on lirait System.getenv() ou un fichier de config manuellement.
     * AVEC SPRING : @Value("${app.jwt.secret}") injecte automatiquement.
     */
    @Value("${app.jwt.secret}")
    private String secret;

    /**
     * Durée de validité du token en millisecondes.
     */
    @Value("${app.jwt.expiration}")
    private long expiration;

    /**
     * Construit la clé de signature HMAC à partir de la clé secrète.
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Génère un JWT token pour un utilisateur.
     *
     * Le token contient :
     * - subject : le username
     * - claim "role" : le rôle de l'utilisateur
     * - issuedAt : date de création
     * - expiration : date d'expiration
     * - signature HMAC-SHA256
     *
     * SANS SPRING : pas d'équivalent direct. On gérerait une session serveur.
     */
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extrait le username depuis le token JWT.
     *
     * SANS SPRING : session.getAttribute("currentUser")
     * AVEC JWT : on parse le token et on extrait le claim "sub" (subject)
     */
    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Extrait le rôle depuis le token JWT.
     */
    public String extractRole(String token) {
        return (String) getClaims(token).get("role");
    }

    /**
     * Vérifie si le token est valide (signature OK + non expiré).
     */
    public boolean isTokenValid(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Parse le token et extrait les claims (payload).
     * Lance une exception si le token est invalide ou expiré.
     */
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}