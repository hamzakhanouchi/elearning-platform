package com.elearning.service;

import com.elearning.dto.LessonDTO;
import com.elearning.model.Course;
import com.elearning.model.Lesson;
import com.elearning.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CourseService courseService;

    public Lesson addLesson(Long courseId, LessonDTO dto) {
        Course course = courseService.getCourseById(courseId);

        Lesson lesson = Lesson.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .orderIndex(dto.getOrderIndex())
                .contentUrl(dto.getContentUrl())
                .contentType(dto.getContentType())
                .course(course)
                .build();

        return lessonRepository.save(lesson);
    }

    public Lesson updateLesson(Long id, LessonDTO dto) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leçon non trouvée : " + id));

        lesson.setTitle(dto.getTitle());
        lesson.setContent(dto.getContent());
        lesson.setOrderIndex(dto.getOrderIndex());
        lesson.setContentUrl(dto.getContentUrl());
        lesson.setContentType(dto.getContentType());

        return lessonRepository.save(lesson);
    }

    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Lesson> getLessonsByCourse(Long courseId) {
        Course course = courseService.getCourseById(courseId);
        return lessonRepository.findByCourseOrderByOrderIndexAsc(course);
    }
}