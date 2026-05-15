package com.elearning.controller;

import com.elearning.config.JwtUtil;
import com.elearning.dto.LoginRequest;
import com.elearning.dto.RegisterRequest;
import com.elearning.model.User;
import com.elearning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * =============================================
 * AUTH CONTROLLER - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING (Servlet d'inscription) :
 *
 * @WebServlet("/register")
 * public class RegisterServlet extends HttpServlet {
 *     protected void doPost(HttpServletRequest req, HttpServletResponse res) {
 *         String username = req.getParameter("username");
 *         String email = req.getParameter("email");
 *         String password = req.getParameter("password");
 *
 *         // Vérification manuelle des doublons en base
 *         UserDAO dao = new UserDAO();
 *         if (dao.existsByUsername(username)) {
 *             res.sendError(400, "Username taken");
 *             return;
 *         }
 *
 *         // Encodage BCrypt manuel
 *         String hashed = BCrypt.hashpw(password, BCrypt.gensalt());
 *         dao.save(new User(username, email, hashed, "STUDENT"));
 *
 *         // Réponse JSON manuelle
 *         res.setContentType("application/json");
 *         res.getWriter().write("{\"message\":\"Inscrit avec succès\"}");
 *     }
 * }
 *
 * AVEC SPRING MVC :
 * - @RestController : indique que toutes les méthodes retournent du JSON (via Jackson)
 * - @RequestMapping : mapping URL centralisé
 * - @RequestBody : désérialisation JSON automatique
 * - ResponseEntity : contrôle fin du statut HTTP et des headers
 * - AuthenticationManager : délègue l'authentification à Spring Security
 *
 * AVANTAGES SPRING :
 * - Pas de setContentType(), getWriter(), getParameter() manuels
 * - Jackson sérialise/désérialise automatiquement le JSON
 * - AuthenticationManager gère BCrypt automatiquement
 * - Code beaucoup plus concis et lisible
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    /**
     * POST /api/auth/register
     * Inscription d'un nouvel étudiant.
     *
     * SANS SPRING : doPost() dans RegisterServlet, paramètres via getParameter().
     * AVEC SPRING : @PostMapping + @RequestBody → Jackson désérialise automatiquement.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.register(
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword()
            );

            // Générer un token JWT directement après inscription
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

            return ResponseEntity.ok(Map.of(
                    "message", "Inscription réussie !",
                    "token", token,
                    "username", user.getUsername(),
                    "role", user.getRole().name()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * POST /api/auth/login
     * Connexion d'un utilisateur existant.
     *
     * SANS SPRING :
     * 1. Charger l'utilisateur depuis la base (UserDAO)
     * 2. Vérifier le mot de passe avec BCrypt.checkpw()
     * 3. Créer une session : session.setAttribute("currentUser", username)
     * 4. Retourner une réponse JSON manuelle
     *
     * AVEC SPRING SECURITY :
     * 1. authenticationManager.authenticate() délègue à UserDetailsService + PasswordEncoder
     * 2. Si authentification OK → générer un JWT stateless
     * 3. Pas de session serveur nécessaire
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Spring Security vérifie automatiquement username + password BCrypt
            // En interne : UserDetailsService.loadUserByUsername() + PasswordEncoder.matches()
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            // Récupérer les infos pour générer le JWT
            User user = userService.findByUsername(request.getUsername());
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "username", user.getUsername(),
                    "role", user.getRole().name(),
                    "message", "Connexion réussie !"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Nom d'utilisateur ou mot de passe incorrect.")
            );
        }
    }
}