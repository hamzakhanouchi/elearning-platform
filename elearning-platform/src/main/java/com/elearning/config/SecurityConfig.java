package com.elearning.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * =============================================
 * SECURITY CONFIG - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING SECURITY - Configuration manuelle :
 *
 * 1. Filtre Servlet manuel (web.xml) :
 * <filter>
 *   <filter-name>SecurityFilter</filter-name>
 *   <filter-class>com.elearning.filter.SecurityFilter</filter-class>
 * </filter>
 * <filter-mapping>
 *   <filter-name>SecurityFilter</filter-name>
 *   <url-pattern>/api/admin/*</url-pattern>
 * </filter-mapping>
 *
 * 2. Classe SecurityFilter manuelle :
 * public class SecurityFilter implements Filter {
 *     public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
 *         HttpServletRequest request = (HttpServletRequest) req;
 *         HttpSession session = request.getSession(false);
 *         if (session == null || session.getAttribute("currentUser") == null) {
 *             ((HttpServletResponse) res).sendError(401);
 *             return;
 *         }
 *         String role = (String) session.getAttribute("role");
 *         if (!role.equals("ADMIN")) {
 *             ((HttpServletResponse) res).sendError(403);
 *             return;
 *         }
 *         chain.doFilter(req, res);
 *     }
 * }
 *
 * 3. Encodage mot de passe sans Spring :
 * BCrypt.hashpw(password, BCrypt.gensalt(12));
 * BCrypt.checkpw(rawPassword, hashedPassword);
 * → On devrait inclure une lib BCrypt externe et l'appeler manuellement.
 *
 * AVEC SPRING SECURITY :
 * - SecurityFilterChain : configuration centralisée et déclarative
 * - PasswordEncoder injecté automatiquement dans tous les services
 * - Chaîne de filtres automatique : CORS → CSRF → Auth → Authorization
 * - SessionCreationPolicy.STATELESS : pas de session HTTP (JWT stateless)
 * - @EnableMethodSecurity : @PreAuthorize dans les contrôleurs
 *
 * AVANTAGES SPRING SECURITY :
 * - Pas de web.xml : configuration Java type-safe
 * - BCryptPasswordEncoder intégré et injectable partout
 * - Chaîne de filtres robuste et éprouvée
 * - CSRF, CORS, XSS : protections intégrées
 * - Tests avec @WithMockUser facilités
 *
 * CHAÎNE DE FILTRES SPRING SECURITY (dans l'ordre) :
 * ChannelProcessingFilter → WebAsyncManagerIntegrationFilter →
 * SecurityContextPersistenceFilter → HeaderWriterFilter →
 * CorsFilter → CsrfFilter → LogoutFilter →
 * UsernamePasswordAuthenticationFilter → [JwtAuthFilter ← notre filtre custom] →
 * ExceptionTranslationFilter → FilterSecurityInterceptor
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    /**
     * Configuration principale de la sécurité HTTP.
     *
     * SANS SPRING : chaque règle d'autorisation = un filtre Servlet + web.xml.
     * AVEC SPRING : tout est déclaratif en Java, lisible, maintenable.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Désactiver CSRF car on utilise JWT stateless (pas de session)
                // SANS SPRING : protection CSRF manuelle avec des tokens cachés dans les formulaires
                .csrf(csrf -> csrf.disable())

                // Configuration CORS
                .cors(cors -> cors.configure(http))

                // Politique de session : STATELESS (JWT, pas de HttpSession)
                // SANS SPRING : session active, HttpSession utilisée pour stocker l'utilisateur
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Règles d'autorisation par route
                .authorizeHttpRequests(auth -> auth

                        // Routes publiques : accessibles sans token
                        // SANS SPRING : pas de filtre sur ces URLs (ou filtre qui laisse passer)
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/courses/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        // Routes réservées à l'admin
                        // SANS SPRING : vérification manuelle de session.getAttribute("role").equals("ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Routes formateur + admin
                        .requestMatchers(HttpMethod.POST, "/api/courses").hasAnyRole("TRAINER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/courses/**").hasAnyRole("TRAINER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/courses/**").hasAnyRole("TRAINER", "ADMIN")
                        .requestMatchers("/api/lessons/**").hasAnyRole("TRAINER", "ADMIN")

                        // Routes étudiant
                        .requestMatchers("/api/enrollments/**").hasAnyRole("STUDENT", "ADMIN")
                        .requestMatchers("/api/certificates/**").hasRole("STUDENT")

                        // Toutes les autres routes nécessitent une authentification
                        .anyRequest().authenticated()
                )

                // Désactiver les headers X-Frame-Options pour H2 Console (dev seulement)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))

                // Insérer notre filtre JWT avant le filtre d'authentification standard
                // SANS SPRING : ordre des filtres géré dans web.xml manuellement
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Encodeur de mots de passe BCrypt.
     *
     * SANS SPRING : on devrait appeler BCrypt.hashpw() manuellement dans chaque service.
     * AVEC SPRING : @Bean injectable partout avec @Autowired PasswordEncoder.
     * Spring Security utilise automatiquement cet encodeur pour l'authentification.
     *
     * BCrypt :
     * - Hash adaptatif (facteur de travail configurable)
     * - Salt intégré (protège contre les rainbow tables)
     * - Standard de l'industrie pour le stockage de mots de passe
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager nécessaire pour l'authentification dans AuthController.
     *
     * SANS SPRING : vérification manuelle du mot de passe dans la Servlet.
     * AVEC SPRING : AuthenticationManager délègue à UserDetailsService + PasswordEncoder.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}