package com.elearning.repository;

import com.elearning.model.Course;
import com.elearning.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * =============================================
 * LESSON REPOSITORY - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING :
 * String sql = "SELECT * FROM lessons WHERE course_id = ? ORDER BY order_index ASC";
 * PreparedStatement ps = conn.prepareStatement(sql);
 * ps.setLong(1, courseId);
 * ResultSet rs = ps.executeQuery();
 * while (rs.next()) { // mapping manuel... }
 *
 * AVEC SPRING DATA :
 * findByCourseOrderByOrderIndexAsc(course)
 * → Spring génère automatiquement la requête triée.
 * Aucun SQL, aucun mapping manuel.
 */
@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    /**
     * Leçons d'un cours, triées par ordre d'affichage.
     * Auto-généré : SELECT l FROM Lesson l WHERE l.course = :course ORDER BY l.orderIndex ASC
     */
    List<Lesson> findByCourseOrderByOrderIndexAsc(Course course);

    /**
     * Compte le nombre de leçons dans un cours.
     * Auto-généré : SELECT COUNT(l) FROM Lesson l WHERE l.course = :course
     */
    long countByCourse(Course course);
}