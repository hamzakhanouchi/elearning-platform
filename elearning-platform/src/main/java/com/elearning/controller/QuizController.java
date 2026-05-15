package com.elearning.controller;

import com.elearning.model.Course;
import com.elearning.model.Quiz;
import com.elearning.model.QuizAttempt;
import com.elearning.service.CourseService;
import com.elearning.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private CourseService courseService;

    @GetMapping("/courses/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> getQuiz(@PathVariable Long courseId, Principal principal) {
        try {
            Quiz quiz = quizService.getQuizByCourse(courseId);
            if (quiz == null) {
                return ResponseEntity.ok(Map.of("hasQuiz", false));
            }
            return ResponseEntity.ok(Map.of(
                    "hasQuiz", true,
                    "quiz", quiz,
                    "hasPassed", quizService.hasPassedQuiz(courseId, principal.getName())
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/courses/{courseId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> submitQuiz(@PathVariable Long courseId,
                                        @RequestBody Map<String, List<Integer>> request,
                                        Principal principal) {
        try {
            List<Integer> answers = request.get("answers");
            QuizAttempt attempt = quizService.submitQuiz(courseId, principal.getName(), answers);
            return ResponseEntity.ok(Map.of(
                    "score", attempt.getScore(),
                    "passed", attempt.getPassed(),
                    "message", attempt.getPassed() ? "Félicitations ! Quiz réussi." : "Quiz non réussi. Réessayez."
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ========== ENDPOINT POUR CRÉER UN QUIZ (FORMATEUR) ==========
    @PostMapping("/courses/{courseId}/quiz")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    public ResponseEntity<?> createQuiz(@PathVariable Long courseId,
                                        @RequestBody Map<String, Object> quizData,
                                        Principal principal) {
        try {
            // Vérifier que le cours existe
            Course course = courseService.getCourseById(courseId);

            // Vérifier que le formateur est propriétaire du cours
            if (!course.getTrainer().getUsername().equals(principal.getName()) &&
                    !principal.getName().equals("admin")) {
                return ResponseEntity.status(403).body(Map.of("error", "Vous n'êtes pas le propriétaire de ce cours"));
            }

            // Créer le quiz
            Quiz quiz = new Quiz();
            quiz.setCourse(course);
            quiz.setTitle((String) quizData.getOrDefault("title", "Quiz Final"));
            quiz.setDescription((String) quizData.getOrDefault("description", ""));

            Object passingScore = quizData.get("passingScore");
            if (passingScore != null) {
                quiz.setPassingScore((Integer) passingScore);
            } else {
                quiz.setPassingScore(70);
            }

            Quiz saved = quizService.createOrUpdateQuiz(courseId, quiz);
            return ResponseEntity.ok(Map.of(
                    "message", "Quiz créé avec succès",
                    "quiz", saved
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}