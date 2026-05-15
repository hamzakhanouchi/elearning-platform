package com.elearning.controller;

import com.elearning.dto.TrainerRequest;
import com.elearning.model.Course;
import com.elearning.model.User;
import com.elearning.service.CourseService;
import com.elearning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    // --- Gestion des formateurs ---
    @PostMapping("/trainers")
    public ResponseEntity<?> createTrainer(@RequestBody TrainerRequest request) {
        try {
            User trainer = userService.createTrainer(
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword()
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Compte formateur créé avec succès.",
                    "username", trainer.getUsername(),
                    "id", trainer.getId()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/trainers")
    public ResponseEntity<List<User>> getAllTrainers() {
        return ResponseEntity.ok(userService.getAllTrainers());
    }

    // --- Gestion des étudiants ---
    @GetMapping("/students")
    public ResponseEntity<List<User>> getAllStudents() {
        return ResponseEntity.ok(userService.getAllStudents());
    }

    // --- Gestion des cours ---
    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    // ========== NOUVEAUX ENDPOINTS POUR CRUD UTILISATEURS ==========

    /**
     * DELETE /api/admin/users/{userId}
     * Supprimer n'importe quel utilisateur (étudiant, formateur, admin).
     */
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        try {
            userService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("message", "Utilisateur supprimé avec succès."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * PUT /api/admin/users/{userId}
     * Modifier un utilisateur (username, email, role, mot de passe optionnel).
     * Exemple de body JSON :
     * {
     *   "username": "nouveau_nom",
     *   "email": "new@email.com",
     *   "role": "TRAINER",
     *   "password": "newpassword123"   (optionnel)
     * }
     */
    @PutMapping("/users/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable Long userId,
                                        @RequestBody Map<String, String> updates) {
        try {
            String username = updates.get("username");
            String email = updates.get("email");
            String role = updates.get("role");
            String password = updates.get("password"); // peut être null ou vide

            User updated = userService.updateUser(userId, username, email, role, password);
            return ResponseEntity.ok(Map.of(
                    "message", "Utilisateur modifié avec succès.",
                    "id", updated.getId(),
                    "username", updated.getUsername(),
                    "email", updated.getEmail(),
                    "role", updated.getRole().name()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}