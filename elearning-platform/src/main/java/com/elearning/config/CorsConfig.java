package com.elearning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * =============================================
 * CORS CONFIG - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING - Headers CORS manuels dans chaque Servlet :
 * response.setHeader("Access-Control-Allow-Origin", "http://localhost:3000");
 * response.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
 * response.setHeader("Access-Control-Allow-Headers", "Authorization,Content-Type");
 * if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
 *     response.setStatus(HttpServletResponse.SC_OK);
 *     return;
 * }
 * → Répété dans chaque Servlet = code dupliqué, difficile à maintenir.
 *
 * AVEC SPRING :
 * - Configuration centralisée dans un seul @Bean
 * - Spring ajoute automatiquement les headers CORS à toutes les réponses
 * - Facile à modifier (changer l'origine en une ligne)
 *
 * AVANTAGES :
 * - DRY (Don't Repeat Yourself)
 * - Cohérence garantie entre tous les endpoints
 * - Gestion automatique des requêtes OPTIONS (preflight)
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Origines autorisées : frontend React (dev) + production si déployé
        configuration.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173"
        ));

        // Méthodes HTTP autorisées
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));

        // Headers autorisés dans les requêtes
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With"
        ));

        // Autoriser l'envoi des credentials (cookies, Authorization header)
        configuration.setAllowCredentials(true);

        // Durée de mise en cache des réponses preflight (en secondes)
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}