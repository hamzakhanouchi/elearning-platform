package com.elearning.repository;

import com.elearning.model.Role;
import com.elearning.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * =============================================
 * USER REPOSITORY - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING (DAO JDBC manuel) :
 * public class UserDAO {
 *     private Connection conn = DriverManager.getConnection(...);
 *
 *     public Optional<User> findByUsername(String username) {
 *         String sql = "SELECT * FROM users WHERE username = ?";
 *         PreparedStatement ps = conn.prepareStatement(sql);
 *         ps.setString(1, username);
 *         ResultSet rs = ps.executeQuery();
 *         if (rs.next()) {
 *             User u = new User();
 *             u.setId(rs.getLong("id"));
 *             u.setUsername(rs.getString("username"));
 *             // ... mapping colonne par colonne
 *             return Optional.of(u);
 *         }
 *         return Optional.empty();
 *     }
 * }
 * → Code répétitif, verbeux, difficile à maintenir.
 *
 * AVEC SPRING DATA JPA :
 * On étend JpaRepository<User, Long> et Spring génère automatiquement :
 * - save(), findById(), findAll(), delete(), count(), etc.
 * - Les méthodes custom (findByUsername) sont générées à partir du nom de la méthode !
 *   Spring parse le nom, génère le SQL : SELECT * FROM users WHERE username = ?
 *
 * AVANTAGES :
 * - Zéro implémentation à écrire pour les opérations CRUD standard
 * - Les query methods éliminent le SQL boilerplate
 * - Gestion automatique des transactions
 * - Facile à tester avec @DataJpaTest
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Recherche un utilisateur par son nom d'utilisateur.
     *
     * SANS SPRING : requête SQL manuelle avec PreparedStatement.
     * AVEC SPRING DATA : Spring génère automatiquement :
     * SELECT u FROM User u WHERE u.username = :username
     */
    Optional<User> findByUsername(String username);

    /**
     * Recherche par email (pour vérifier les doublons à l'inscription).
     * Query auto-générée : SELECT u FROM User u WHERE u.email = :email
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie l'existence d'un username (évite un SELECT complet).
     * Query auto-générée : SELECT COUNT(u) > 0 FROM User u WHERE u.username = :username
     */
    boolean existsByUsername(String username);

    /**
     * Vérifie l'existence d'un email.
     */
    boolean existsByEmail(String email);

    /**
     * Liste tous les utilisateurs d'un rôle donné.
     *
     * SANS SPRING : SELECT * FROM users WHERE role = ?
     * AVEC SPRING DATA : méthode générée automatiquement depuis le nom.
     */
    List<User> findByRole(Role role);
}