package com.elearning.controller;

import com.elearning.model.Enrollment;
import com.elearning.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * =============================================
 * ENROLLMENT CONTROLLER - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING - Gestion du panier/inscription via session :
 * HttpSession session = request.getSession();
 * List<Long> enrolledCourses = (List<Long>) session.getAttribute("enrollments");
 * if (enrolledCourses == null) enrolledCourses = new ArrayList<>();
 * enrolledCourses.add(courseId);
 * session.setAttribute("enrollments", enrolledCourses);
 * // Pas persisté en base, perdu si session expire !
 *
 * AVEC SPRING :
 * - Les inscriptions sont persistées en base via EnrollmentRepository
 * - Principal (utilisateur connecté) injecté automatiquement
 * - @PreAuthorize("hasRole('STUDENT')") : vérification déclarative du rôle
 * - Pas de gestion de session manuelle
 *
 * AVANTAGES SPRING :
 * - Données persistées, pas perdues à la fin de session
 * - Vérification d'authentification automatique (JWT + Spring Security)
 * - Code propre et séparé (contrôleur ≠ logique métier)
 */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    /**
     * POST /api/enrollments/{courseId}
     * S'inscrire à un cours.
     *
     * Principal.getName() : username extrait automatiquement du JWT par Spring Security.
     * SANS SPRING : session.getAttribute("currentUser")
     */
    @PostMapping("/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> enroll(@PathVariable Long courseId, Principal principal) {
        try {
            Enrollment enrollment = enrollmentService.enroll(courseId, principal.getName());
            return ResponseEntity.ok(Map.of(
                    "message", "Inscription réussie !",
                    "enrollmentId", enrollment.getId()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * PUT /api/enrollments/{courseId}/progress
     * Mettre à jour la progression.
     */
    @PutMapping("/{courseId}/progress")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> updateProgress(@PathVariable Long courseId,
                                            @RequestBody Map<String, Integer> body,
                                            Principal principal) {
        try {
            int progress = body.getOrDefault("progress", 0);
            Enrollment enrollment = enrollmentService.updateProgress(
                    courseId, principal.getName(), progress
            );
            return ResponseEntity.ok(Map.of(
                    "progress", enrollment.getProgress(),
                    "completed", enrollment.getCompleted()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/enrollments/my
     * Mes cours inscrits.
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<Enrollment>> getMyEnrollments(Principal principal) {
        return ResponseEntity.ok(enrollmentService.getMyEnrollments(principal.getName()));
    }
}