package com.elearning.repository;

import com.elearning.model.Course;
import com.elearning.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * =============================================
 * COURSE REPOSITORY - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING (JDBC/DAO classique) :
 * public List<Course> searchByKeyword(String keyword) {
 *     String sql = "SELECT c.*, u.username as trainer_name " +
 *                  "FROM courses c JOIN users u ON c.trainer_id = u.id " +
 *                  "WHERE c.title LIKE ? OR c.description LIKE ?";
 *     PreparedStatement ps = conn.prepareStatement(sql);
 *     ps.setString(1, "%" + keyword + "%");
 *     ps.setString(2, "%" + keyword + "%");
 *     ResultSet rs = ps.executeQuery();
 *     List<Course> courses = new ArrayList<>();
 *     while (rs.next()) {
 *         Course c = new Course();
 *         c.setId(rs.getLong("id"));
 *         // ... mapping manuel
 *         courses.add(c);
 *     }
 *     return courses;
 * }
 *
 * AVEC SPRING DATA JPA :
 * @Query("SELECT c FROM Course c WHERE c.title LIKE %:kw% OR c.description LIKE %:kw%")
 * List<Course> searchByKeyword(@Param("kw") String keyword);
 * → Beaucoup plus lisible, moins de code, pas de mapping manuel.
 *
 * AVANTAGES SPRING DATA :
 * - @Query avec JPQL : plus lisible que SQL brut, indépendant de la base
 * - Spring gère les PreparedStatement et le mapping automatiquement
 * - findByTrainer() généré depuis le nom de la méthode (zéro SQL)
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    /**
     * Recherche par mot-clé dans le titre ou la description.
     *
     * SANS SPRING : requête SQL avec LIKE et mapping manuel ResultSet.
     * AVEC SPRING : @Query JPQL, Spring gère tout le reste.
     */
    @Query("SELECT c FROM Course c WHERE " +
            "LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Course> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Tous les cours d'un formateur donné.
     * Query auto-générée : SELECT c FROM Course c WHERE c.trainer = :trainer
     */
    List<Course> findByTrainer(User trainer);

    /**
     * Tri des cours par date de création décroissante.
     * Auto-généré : SELECT c FROM Course c ORDER BY c.createdAt DESC
     */
    List<Course> findAllByOrderByCreatedAtDesc();
}