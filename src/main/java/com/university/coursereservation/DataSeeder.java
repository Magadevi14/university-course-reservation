package com.university.coursereservation;

import com.university.coursereservation.entity.User;
import com.university.coursereservation.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component // 👈 Tells Spring Boot to run this when the app starts
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) { // Only creates users if DB is empty
            saveUser("admin_user", "pass123", "ROLE_ADMIN");
            saveUser("instructor_user", "pass123", "ROLE_INSTRUCTOR");
            saveUser("student_user", "pass123", "ROLE_STUDENT");
            System.out.println("✅ TEST USERS CREATED IN DATABASE!");
        }
    }

    private void saveUser(String username, String password, String role) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(password)); // Hashes the password securely
        u.setRole(role);
        userRepository.save(u);
    }
}