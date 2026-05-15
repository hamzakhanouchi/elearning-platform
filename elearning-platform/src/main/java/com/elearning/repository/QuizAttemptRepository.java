package com.elearning.repository;

import com.elearning.model.Quiz;
import com.elearning.model.QuizAttempt;
import com.elearning.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    Optional<QuizAttempt> findTopByStudentAndQuizOrderByAttemptedAtDesc(User student, Quiz quiz);

    boolean existsByStudentAndQuizAndPassedTrue(User student, Quiz quiz);
}