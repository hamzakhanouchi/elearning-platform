package com.elearning.repository;

import com.elearning.model.Course;
import com.elearning.model.Enrollment;
import com.elearning.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * =============================================
 * ENROLLMENT REPOSITORY - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING - Gestion des relations en JDBC (table de jointure) :
 * La table enrollments est une table d'association entre users et courses,
 * avec des colonnes supplémentaires (progress, completed).
 *
 * Pour vérifier si un étudiant est déjà inscrit :
 * String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?";
 * PreparedStatement ps = conn.prepareStatement(sql);
 * ps.setLong(1, studentId);
 * ps.setLong(2, courseId);
 * ResultSet rs = ps.executeQuery();
 * boolean exists = rs.next() && rs.getInt(1) > 0;
 *
 * AVEC SPRING DATA JPA :
 * boolean exists = enrollmentRepository.existsByStudentAndCourse(student, course);
 * → Une ligne, lisible, sans SQL.
 *
 * AVANTAGES SPRING :
 * - Méthodes booléennes générées automatiquement (existsBy...)
 * - Relations @ManyToOne remplacent les JOINs SQL
 * - Pas de mapping ResultSet manuel
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    /**
     * Toutes les inscriptions d'un étudiant.
     * Auto-généré : SELECT e FROM Enrollment e WHERE e.student = :student
     */
    List<Enrollment> findByStudent(User student);

    /**
     * Inscription spécifique (étudiant + cours).
     */
    Optional<Enrollment> findByStudentAndCourse(User student, Course course);

    /**
     * Vérifie si l'étudiant est déjà inscrit au cours.
     * SANS SPRING : SELECT COUNT(*) FROM enrollments WHERE student_id=? AND course_id=?
     * AVEC SPRING DATA : méthode auto-générée.
     */
    boolean existsByStudentAndCourse(User student, Course course);

    /**
     * Nombre d'étudiants inscrits à un cours.
     */
    long countByCourse(Course course);
}