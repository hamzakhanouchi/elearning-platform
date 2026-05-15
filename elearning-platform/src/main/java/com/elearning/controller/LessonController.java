package com.elearning.controller;

import com.elearning.dto.LessonDTO;
import com.elearning.model.Lesson;
import com.elearning.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * LESSON CONTROLLER
 *
 * SANS SPRING : Servlet par opération (AddLessonServlet, UpdateLessonServlet, etc.)
 * AVEC SPRING : Un seul @RestController, méthodes mappées par annotations.
 */
@RestController
@RequestMapping("/api")
public class LessonController {

    @Autowired
    private LessonService lessonService;

    /**
     * POST /api/courses/{courseId}/lessons
     * Ajouter une leçon à un cours.
     */
    @PostMapping("/courses/{courseId}/lessons")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<?> addLesson(@PathVariable Long courseId,
                                       @RequestBody LessonDTO dto) {
        try {
            Lesson lesson = lessonService.addLesson(courseId, dto);
            return ResponseEntity.ok(lesson);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * PUT /api/lessons/{id}
     * Modifier une leçon.
     */
    @PutMapping("/lessons/{id}")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<?> updateLesson(@PathVariable Long id,
                                          @RequestBody LessonDTO dto) {
        try {
            Lesson lesson = lessonService.updateLesson(id, dto);
            return ResponseEntity.ok(lesson);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/lessons/{id}
     * Supprimer une leçon.
     */
    @DeleteMapping("/lessons/{id}")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<?> deleteLesson(@PathVariable Long id) {
        try {
            lessonService.deleteLesson(id);
            return ResponseEntity.ok(Map.of("message", "Leçon supprimée."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}