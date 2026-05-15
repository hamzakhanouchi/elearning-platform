package com.elearning.service;

import com.elearning.model.Role;
import com.elearning.model.User;
import com.elearning.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé : " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    public User register(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Ce nom d'utilisateur est déjà pris.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Cet email est déjà utilisé.");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.STUDENT)
                .build();

        return userRepository.save(user);
    }

    public User createTrainer(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Ce nom d'utilisateur est déjà pris.");
        }

        User trainer = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.TRAINER)
                .build();

        return userRepository.save(trainer);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + username));
    }

    public List<User> getAllStudents() {
        return userRepository.findByRole(Role.STUDENT);
    }

    public List<User> getAllTrainers() {
        return userRepository.findByRole(Role.TRAINER);
    }

    // ========== NOUVELLES MÉTHODES POUR ADMIN CRUD ==========

    /**
     * Supprime un utilisateur par son ID.
     */
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID : " + userId);
        }
        userRepository.deleteById(userId);
    }

    /**
     * Met à jour un utilisateur (username, email, role, mot de passe optionnel).
     */
    public User updateUser(Long userId, String username, String email, String role, String password) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + userId));

        if (username != null && !username.isEmpty()) {
            if (!user.getUsername().equals(username) && userRepository.existsByUsername(username)) {
                throw new RuntimeException("Ce nom d'utilisateur est déjà utilisé.");
            }
            user.setUsername(username);
        }
        if (email != null && !email.isEmpty()) {
            if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
                throw new RuntimeException("Cet email est déjà utilisé.");
            }
            user.setEmail(email);
        }
        if (role != null && !role.isEmpty()) {
            user.setRole(Role.valueOf(role));
        }
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }

        return userRepository.save(user);
    }
}