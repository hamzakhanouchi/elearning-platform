package com.elearning.controller;

import com.elearning.model.Lesson;
import com.elearning.model.LessonProgress;
import com.elearning.model.User;
import com.elearning.repository.LessonProgressRepository;
import com.elearning.repository.LessonRepository;
import com.elearning.service.LessonProgressService;
import com.elearning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/progress")
@PreAuthorize("hasRole('STUDENT')")
public class LessonProgressController {

    @Autowired
    private LessonProgressService lessonProgressService;

    @Autowired
    private UserService userService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @PostMapping("/lessons/{lessonId}/complete")
    public ResponseEntity<?> markLessonComplete(@PathVariable Long lessonId, Principal principal) {
        try {
            LessonProgress progress = lessonProgressService.markLessonComplete(lessonId, principal.getName());
            return ResponseEntity.ok(Map.of(
                    "message", "Leçon marquée comme terminée",
                    "completed", progress.getCompleted()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/lessons/{lessonId}/status")
    public ResponseEntity<?> getLessonStatus(@PathVariable Long lessonId, Principal principal) {
        try {
            User student = userService.findByUsername(principal.getName());
            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new RuntimeException("Leçon non trouvée"));

            Optional<LessonProgress> progress = lessonProgressRepository.findByStudentAndLesson(student, lesson);
            boolean completed = progress.isPresent() && progress.get().getCompleted();

            return ResponseEntity.ok(Map.of("completed", completed));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}