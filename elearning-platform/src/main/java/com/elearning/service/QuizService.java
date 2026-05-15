package com.elearning.service;

import com.elearning.model.*;
import com.elearning.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private EnrollmentService enrollmentService;

    public Quiz getQuizByCourse(Long courseId) {
        Course course = enrollmentService.getCourseById(courseId);
        return quizRepository.findByCourse(course).orElse(null);
    }

    public Quiz createOrUpdateQuiz(Long courseId, Quiz quiz) {
        Course course = enrollmentService.getCourseById(courseId);
        quiz.setCourse(course);
        return quizRepository.save(quiz);
    }

    public QuizAttempt submitQuiz(Long courseId, String studentUsername, List<Integer> answers) {
        User student = enrollmentService.getUserByUsername(studentUsername);
        Course course = enrollmentService.getCourseById(courseId);
        Quiz quiz = quizRepository.findByCourse(course)
                .orElseThrow(() -> new RuntimeException("Quiz non trouvé pour ce cours"));

        // Calculer le score
        int score = 0;
        List<QuizQuestion> questions = quiz.getQuestions();

        for (int i = 0; i < questions.size() && i < answers.size(); i++) {
            if (questions.get(i).getCorrectOption().equals(answers.get(i))) {
                score += 100 / questions.size();
            }
        }

        boolean passed = score >= quiz.getPassingScore();

        QuizAttempt attempt = QuizAttempt.builder()
                .student(student)
                .quiz(quiz)
                .score(score)
                .passed(passed)
                .build();

        QuizAttempt saved = quizAttemptRepository.save(attempt);

        if (passed) {
            enrollmentService.markQuizPassed(courseId, studentUsername);
        }

        return saved;
    }

    public boolean hasPassedQuiz(Long courseId, String studentUsername) {
        User student = enrollmentService.getUserByUsername(studentUsername);
        Course course = enrollmentService.getCourseById(courseId);
        Quiz quiz = quizRepository.findByCourse(course).orElse(null);

        if (quiz == null) return false;

        return quizAttemptRepository.existsByStudentAndQuizAndPassedTrue(student, quiz);
    }

}