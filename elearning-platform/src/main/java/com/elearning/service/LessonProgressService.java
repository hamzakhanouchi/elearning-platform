package com.elearning.service;

import com.elearning.model.*;
import com.elearning.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LessonProgressService {

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private EnrollmentService enrollmentService;

    public LessonProgress markLessonComplete(Long lessonId, String studentUsername) {
        User student = enrollmentService.getUserByUsername(studentUsername);
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Leçon non trouvée"));

        LessonProgress progress = lessonProgressRepository.findByStudentAndLesson(student, lesson)
                .orElse(LessonProgress.builder()
                        .student(student)
                        .lesson(lesson)
                        .completed(false)
                        .build());

        progress.setCompleted(true);
        LessonProgress saved = lessonProgressRepository.save(progress);

        // Mettre à jour la progression globale du cours
        updateCourseProgress(student, lesson.getCourse());

        return saved;
    }

    private void updateCourseProgress(User student, Course course) {
        List<Lesson> lessons = lessonRepository.findByCourseOrderByOrderIndexAsc(course);
        long completedCount = lessonProgressRepository.countByStudentAndLessonInAndCompletedTrue(student, lessons);

        int progressPercent = lessons.isEmpty() ? 0 : (int) ((completedCount * 100) / lessons.size());

        enrollmentService.updateProgress(course.getId(), student.getUsername(), progressPercent);
    }

    public List<LessonProgress> getStudentProgress(Long courseId, String studentUsername) {
        User student = enrollmentService.getUserByUsername(studentUsername);
        Course course = enrollmentService.getCourseById(courseId);
        List<Lesson> lessons = lessonRepository.findByCourseOrderByOrderIndexAsc(course);
        return lessonProgressRepository.findByStudentAndLessonIn(student, lessons);
    }
}
