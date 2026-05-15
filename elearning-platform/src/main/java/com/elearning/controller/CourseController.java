package com.elearning.controller;

import com.elearning.dto.CourseDTO;
import com.elearning.model.Course;
import com.elearning.service.CourseService;
import com.elearning.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * =============================================
 * COURSE CONTROLLER - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING - Une Servlet par opération CRUD :
 * - CourseListServlet → GET /courses
 * - CourseCreateServlet → POST /courses
 * - CourseUpdateServlet → PUT /courses/{id}
 * - CourseDeleteServlet → DELETE /courses/{id}
 * Chaque Servlet gère manuellement : parsing JSON, vérification des rôles,
 * appel DAO, construction de la réponse JSON.
 *
 * AVEC SPRING MVC :
 * - Un seul @RestController regroupe toutes les opérations
 * - @GetMapping, @PostMapping, etc. : mapping déclaratif
 * - @PathVariable, @RequestParam : extraction automatique des paramètres
 * - @PreAuthorize : vérification des rôles déclarative
 * - Principal : utilisateur connecté injecté automatiquement par Spring Security
 *
 * AVANTAGES SPRING :
 * - Code 5x moins verbeux qu'avec des Servlets
 * - Vérification des rôles déclarative (pas de if/else dans chaque méthode)
 * - Principal injecté automatiquement (pas de session.getAttribute())
 * - ResponseEntity gère les statuts HTTP proprement
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private LessonService lessonService;

    /**
     * GET /api/courses
     * Liste tous les cours - public.
     */
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    /**
     * GET /api/courses/{id}
     * Détail d'un cours avec ses leçons - public.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCourse(@PathVariable Long id) {
        try {
            Course course = courseService.getCourseById(id);
            return ResponseEntity.ok(Map.of(
                    "course", course,
                    "lessons", lessonService.getLessonsByCourse(id)
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * GET /api/courses/search?keyword=java
     * Recherche par mot-clé - public.
     *
     * SANS SPRING : request.getParameter("keyword") dans la Servlet.
     * AVEC SPRING : @RequestParam extrait automatiquement le paramètre d'URL.
     */
    @GetMapping("/search")
    public ResponseEntity<List<Course>> searchCourses(@RequestParam String keyword) {
        return ResponseEntity.ok(courseService.searchCourses(keyword));
    }

    /**
     * GET /api/courses/my
     * Cours du formateur connecté.
     *
     * Principal : utilisateur connecté injecté automatiquement par Spring Security.
     * SANS SPRING : session.getAttribute("currentUser")
     */
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<List<Course>> getMyCourses(Principal principal) {
        return ResponseEntity.ok(courseService.getCoursesByTrainer(principal.getName()));
    }

    /**
     * POST /api/courses
     * Créer un cours - TRAINER ou ADMIN seulement.
     *
     * @PreAuthorize : vérifié automatiquement par Spring Security avant l'exécution.
     * SANS SPRING : vérification manuelle du rôle en début de Servlet.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<?> createCourse(@RequestBody CourseDTO dto, Principal principal) {
        try {
            Course course = courseService.createCourse(dto, principal.getName());
            return ResponseEntity.ok(course);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * PUT /api/courses/{id}
     * Modifier un cours.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<?> updateCourse(@PathVariable Long id,
                                          @RequestBody CourseDTO dto,
                                          Principal principal) {
        try {
            Course course = courseService.updateCourse(id, dto, principal.getName());
            return ResponseEntity.ok(course);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/courses/{id}
     * Supprimer un cours.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id, Principal principal) {
        try {
            courseService.deleteCourse(id, principal.getName());
            return ResponseEntity.ok(Map.of("message", "Cours supprimé avec succès."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}