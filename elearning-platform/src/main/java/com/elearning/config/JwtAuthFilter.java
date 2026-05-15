package com.elearning.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * =============================================
 * JWT AUTH FILTER - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING - Filtre Servlet manuel :
 *
 * public class AuthFilter implements Filter {
 *     @Override
 *     public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
 *             throws IOException, ServletException {
 *         HttpServletRequest request = (HttpServletRequest) req;
 *         HttpServletResponse response = (HttpServletResponse) res;
 *
 *         // 1. Récupérer le token depuis le header
 *         String authHeader = request.getHeader("Authorization");
 *         if (authHeader == null || !authHeader.startsWith("Bearer ")) {
 *             response.sendError(401, "Token manquant");
 *             return;
 *         }
 *
 *         // 2. Valider manuellement le token (bibliothèque JWT externe)
 *         String token = authHeader.substring(7);
 *         // ... vérification manuelle ...
 *
 *         // 3. Stocker l'utilisateur dans la session
 *         request.setAttribute("currentUser", username);
 *         request.setAttribute("role", role);
 *
 *         chain.doFilter(req, res);
 *     }
 * }
 * // Enregistrement dans web.xml :
 * // <filter><filter-name>auth</filter-name><filter-class>AuthFilter</filter-class></filter>
 * // <filter-mapping><filter-name>auth</filter-name><url-pattern>/api/*</url-pattern></filter-mapping>
 *
 * AVEC SPRING SECURITY :
 * - On étend OncePerRequestFilter : garanti d'être exécuté UNE SEULE FOIS par requête
 * - @Component : Spring enregistre automatiquement le filtre dans la chaîne de filtres
 * - SecurityContextHolder : Spring gère le contexte de sécurité de façon thread-safe
 * - UsernamePasswordAuthenticationToken : objet d'authentification standard Spring
 * - Pas de web.xml : configuration déclarative dans SecurityConfig
 *
 * AVANTAGES SPRING SECURITY :
 * - Intégration automatique dans la SecurityFilterChain
 * - SecurityContextHolder thread-safe (ThreadLocal)
 * - @PreAuthorize fonctionne automatiquement grâce au SecurityContext
 * - Testable avec @WithMockUser dans les tests
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Méthode principale du filtre, exécutée pour chaque requête HTTP.
     *
     * Logique :
     * 1. Lire le header Authorization
     * 2. Extraire le token Bearer
     * 3. Valider le token avec JwtUtil
     * 4. Créer un objet Authentication et le stocker dans SecurityContextHolder
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Récupérer le header Authorization
        String authHeader = request.getHeader("Authorization");

        // Si pas de header Bearer → continuer sans authentification
        // (Spring Security rejettera si la route est protégée)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extraire le token (enlever "Bearer ")
        String token = authHeader.substring(7);

        // 3. Valider le token
        if (!jwtUtil.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Extraire username et rôle
        String username = jwtUtil.extractUsername(token);
        String role = jwtUtil.extractRole(token);

        // 5. Créer l'objet d'authentification Spring Security
        // SANS SPRING : on ferait request.setAttribute("currentUser", username)
        // AVEC SPRING : UsernamePasswordAuthenticationToken intègre username + rôles
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );
        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        // 6. Stocker dans le SecurityContext (thread-safe via ThreadLocal)
        // SANS SPRING : request.setAttribute("role", role) → pas thread-safe,
        // accessible seulement dans le thread courant via la requête.
        // AVEC SPRING : SecurityContextHolder est automatiquement propagé
        // à tous les filtres et contrôleurs du même thread.
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}