package com.elearning.service;

import com.elearning.model.Course;
import com.elearning.model.Enrollment;
import com.elearning.model.Lesson;
import com.elearning.model.User;
import com.elearning.repository.EnrollmentRepository;
import com.elearning.repository.LessonProgressRepository;
import com.elearning.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    /**
     * Inscrit un étudiant à un cours.
     */
    public Enrollment enroll(Long courseId, String studentUsername) {
        User student = userService.findByUsername(studentUsername);
        Course course = courseService.getCourseById(courseId);

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new RuntimeException("Vous êtes déjà inscrit à ce cours.");
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .progress(0)
                .completed(false)
                .quizPassed(false)
                .certificateIssued(false)
                .build();

        return enrollmentRepository.save(enrollment);
    }

    /**
     * Met à jour la progression de l'étudiant dans un cours.
     */
    public Enrollment updateProgress(Long courseId, String studentUsername, int progress) {
        User student = userService.findByUsername(studentUsername);
        Course course = courseService.getCourseById(courseId);

        Enrollment enrollment = enrollmentRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new RuntimeException("Vous n'êtes pas inscrit à ce cours."));

        enrollment.setProgress(Math.min(100, Math.max(0, progress)));

        // Si toutes les leçons sont complétées et le quiz réussi, marquer comme complété
        List<Lesson> lessons = lessonRepository.findByCourseOrderByOrderIndexAsc(course);
        long completedCount = lessonProgressRepository.countByStudentAndLessonInAndCompletedTrue(student, lessons);

        if (completedCount == lessons.size() && enrollment.getQuizPassed()) {
            enrollment.setCompleted(true);
            enrollment.setProgress(100);
        } else {
            enrollment.setCompleted(progress >= 100);
        }

        return enrollmentRepository.save(enrollment);
    }

    /**
     * Liste les inscriptions d'un étudiant.
     */
    @Transactional(readOnly = true)
    public List<Enrollment> getMyEnrollments(String studentUsername) {
        User student = userService.findByUsername(studentUsername);
        return enrollmentRepository.findByStudent(student);
    }

    /**
     * Récupère une inscription spécifique (pour générer le certificat).
     */
    @Transactional(readOnly = true)
    public Enrollment getEnrollment(Long courseId, String studentUsername) {
        User student = userService.findByUsername(studentUsername);
        Course course = courseService.getCourseById(courseId);

        return enrollmentRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée."));
    }

    /**
     * Marque le quiz comme réussi pour un étudiant.
     */
    public Enrollment markQuizPassed(Long courseId, String studentUsername) {
        User student = userService.findByUsername(studentUsername);
        Course course = courseService.getCourseById(courseId);

        Enrollment enrollment = enrollmentRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée."));

        enrollment.setQuizPassed(true);

        // Vérifier si toutes les leçons sont complétées
        List<Lesson> lessons = lessonRepository.findByCourseOrderByOrderIndexAsc(course);
        long completedCount = lessonProgressRepository.countByStudentAndLessonInAndCompletedTrue(student, lessons);

        if (completedCount == lessons.size()) {
            enrollment.setCompleted(true);
            enrollment.setProgress(100);
        }

        return enrollmentRepository.save(enrollment);
    }

    /**
     * Marque le certificat comme délivré.
     */
    public Enrollment markCertificateIssued(Long courseId, String studentUsername) {
        User student = userService.findByUsername(studentUsername);
        Course course = courseService.getCourseById(courseId);

        Enrollment enrollment = enrollmentRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée."));

        enrollment.setCertificateIssued(true);
        return enrollmentRepository.save(enrollment);
    }

    /**
     * Vérifie si un étudiant a accès au contenu d'un cours.
     */
    @Transactional(readOnly = true)
    public boolean hasAccessToCourse(Long courseId, String studentUsername) {
        User student = userService.findByUsername(studentUsername);
        Course course = courseService.getCourseById(courseId);
        return enrollmentRepository.existsByStudentAndCourse(student, course);
    }

    /**
     * Récupère un utilisateur par son nom d'utilisateur.
     */
    public User getUserByUsername(String username) {
        return userService.findByUsername(username);
    }

    /**
     * Récupère un cours par son ID.
     */
    public Course getCourseById(Long courseId) {
        return courseService.getCourseById(courseId);
    }
}