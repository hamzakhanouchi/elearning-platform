package com.elearning.service;

import com.elearning.dto.CourseDTO;
import com.elearning.model.Course;
import com.elearning.model.User;
import com.elearning.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * =============================================
 * COURSE SERVICE - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING - DAO avec JDBC :
 * public class CourseDAO {
 *     public Course save(Course course) {
 *         String sql = "INSERT INTO courses (title, description, duration, trainer_id, created_at) VALUES (?,?,?,?,?)";
 *         try (Connection conn = DriverManager.getConnection(url, user, pass);
 *              PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
 *             ps.setString(1, course.getTitle());
 *             ps.setString(2, course.getDescription());
 *             ps.setInt(3, course.getDuration());
 *             ps.setLong(4, course.getTrainer().getId());
 *             ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
 *             ps.executeUpdate();
 *             ResultSet keys = ps.getGeneratedKeys();
 *             if (keys.next()) course.setId(keys.getLong(1));
 *         }
 *         return course;
 *     }
 * }
 *
 * AVEC SPRING DATA JPA :
 * courseRepository.save(course); // UNE LIGNE !
 * Spring gère la connexion, la transaction, l'INSERT, et l'ID généré automatiquement.
 *
 * AVANTAGES SPRING :
 * - @Transactional : rollback automatique en cas d'exception
 * - Pas de gestion manuelle de Connection, PreparedStatement, ResultSet
 * - Le service ne connaît pas la base de données (découplage)
 */
@Service
@Transactional
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserService userService;

    /**
     * Liste tous les cours, triés par date de création décroissante.
     *
     * SANS SPRING : SELECT * FROM courses ORDER BY created_at DESC + mapping ResultSet.
     * AVEC SPRING DATA : findAllByOrderByCreatedAtDesc() → query auto-générée.
     */
    @Transactional(readOnly = true)
    public List<Course> getAllCourses() {
        return courseRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Récupère un cours par son ID.
     *
     * SANS SPRING : SELECT * FROM courses WHERE id = ? + JOIN pour trainer + JOIN pour lessons.
     * AVEC JPA : findById() charge automatiquement le cours + le trainer (EAGER).
     */
    @Transactional(readOnly = true)
    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec l'ID : " + id));
    }

    /**
     * Recherche des cours par mot-clé.
     *
     * SANS SPRING : SELECT ... WHERE title LIKE ? OR description LIKE ?
     * AVEC SPRING DATA : @Query JPQL dans le repository → lisible et maintenable.
     */
    @Transactional(readOnly = true)
    public List<Course> searchCourses(String keyword) {
        return courseRepository.searchByKeyword(keyword);
    }

    /**
     * Crée un nouveau cours.
     *
     * SANS SPRING : INSERT SQL manuel dans CourseDAO.
     * AVEC SPRING : courseRepository.save() gère tout, transaction automatique.
     */
    public Course createCourse(CourseDTO dto, String trainerUsername) {
        User trainer = userService.findByUsername(trainerUsername);

        Course course = Course.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .duration(dto.getDuration())
                .trainer(trainer)
                .build();

        return courseRepository.save(course);
    }

    /**
     * Modifie un cours existant.
     *
     * SANS SPRING : UPDATE courses SET title=?, description=?, duration=? WHERE id=?
     * AVEC SPRING DATA : on modifie l'entité et save() génère l'UPDATE automatiquement.
     * Hibernate détecte les changements (dirty checking) et génère l'UPDATE SQL.
     */
    public Course updateCourse(Long id, CourseDTO dto, String username) {
        Course course = getCourseById(id);

        // Vérifier que l'utilisateur est le formateur du cours ou un admin
        User user = userService.findByUsername(username);
        if (!course.getTrainer().getId().equals(user.getId()) &&
                !user.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Non autorisé à modifier ce cours.");
        }

        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setDuration(dto.getDuration());

        // Dirty checking Hibernate : save() → UPDATE SQL automatique
        return courseRepository.save(course);
    }

    /**
     * Supprime un cours.
     *
     * SANS SPRING : DELETE FROM courses WHERE id = ? + gestion manuelle des clés étrangères.
     * AVEC JPA : cascade = CascadeType.ALL supprime aussi les leçons associées.
     */
    public void deleteCourse(Long id, String username) {
        Course course = getCourseById(id);
        User user = userService.findByUsername(username);

        if (!course.getTrainer().getId().equals(user.getId()) &&
                !user.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Non autorisé à supprimer ce cours.");
        }

        courseRepository.delete(course);
    }

    /**
     * Cours d'un formateur spécifique.
     */
    @Transactional(readOnly = true)
    public List<Course> getCoursesByTrainer(String trainerUsername) {
        User trainer = userService.findByUsername(trainerUsername);
        return courseRepository.findByTrainer(trainer);
    }
}