package com.elearning;

import com.elearning.model.*;
import com.elearning.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class ElearningApplication {

	public static void main(String[] args) {
		SpringApplication.run(ElearningApplication.class, args);
	}

	@Bean
	CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			// Créer l'admin seulement si la table est vide
			if (userRepository.count() == 0) {
				User admin = User.builder()
						.username("admin")
						.email("admin@elearning.com")
						.password(passwordEncoder.encode("admin123"))
						.role(Role.ADMIN)
						.build();
				userRepository.save(admin);
				System.out.println("✅ Compte admin créé");
				System.out.println("   Utilisateur : admin / admin123");
			} else {
				System.out.println("ℹ️ Base de données déjà initialisée - " + userRepository.count() + " utilisateurs existants");
			}
		};
	}
}