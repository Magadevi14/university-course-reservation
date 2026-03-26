package com.university.coursereservation.controller;

import com.university.coursereservation.entity.User;
import com.university.coursereservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // 1. Show the Registration Page
    @GetMapping("/register")
    public String showRegistrationPage() {
        return "register";
    }

    // 2. Handle the Registration Form Submission
    @PostMapping("/register")
    public String registerStudent(@RequestParam String username, 
                                  @RequestParam String password, 
                                  Model model) {
        
        // Check if username is already taken
        if (userRepository.findByUsername(username).isPresent()) {
            model.addAttribute("error", "Username is already taken! Try another one.");
            return "register";
        }

        // Create and save new student
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password)); // 🔒 Encrypt it!
        newUser.setRole("ROLE_STUDENT"); // Automatically assign Student role
        userRepository.save(newUser);

        model.addAttribute("success", "Registration successful! You can now log in.");
        return "register";
    }
}