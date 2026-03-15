package com.example.usercrud.service;

import com.example.usercrud.model.User;
import com.example.usercrud.repository.UserRepository;
import com.example.usercrud.util.PasswordUtil;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repo;
    private final BCryptPasswordEncoder encoder;
    private final EmailService emailService;

    public UserService(UserRepository repo,
                       BCryptPasswordEncoder encoder,
                       EmailService emailService) {
        this.repo = repo;
        this.encoder = encoder;
        this.emailService = emailService;
    }

    // ================= REGISTER =================
    public User registerUser(User user) {

        // Check duplicate username
        if (repo.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        // Check duplicate email
        if (repo.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // Generate temporary password
        String rawPassword = PasswordUtil.generatePassword();

        // Encrypt password
        user.setPassword(encoder.encode(rawPassword));
        user.setFirstLogin(true);

        User savedUser = repo.save(user);

        // Send email
        try {
            emailService.sendPasswordEmail(user.getEmail(), rawPassword);
        } catch (Exception e) {
            System.out.println("Email sending failed: " + e.getMessage());
        }

        return savedUser;
    }

    // ================= LOGIN =================
    public void login(String username, String password) {

        User user = repo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        if (user.isFirstLogin()) {
            throw new RuntimeException("Please reset your password first");
        }
    }

    // ================= RESET PASSWORD =================
    public String resetPassword(String username, String newPassword) {

        User user = repo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(encoder.encode(newPassword));
        user.setFirstLogin(false);

        repo.save(user);

        return "Password updated successfully";
    }

    // ================= GET ALL USERS =================
    public List<User> getAllUsers() {
        return repo.findAll();
    }

    // ================= GET USER BY ID =================
    public User getUserById(Long id) {

        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ================= UPDATE USER =================
    public User updateUser(Long id, User user) {

        User existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        existing.setUsername(user.getUsername());
        existing.setFirstName(user.getFirstName());
        existing.setLastName(user.getLastName());
        existing.setEmail(user.getEmail());
        existing.setPhoneNumber(user.getPhoneNumber());
        existing.setModifiedBy(user.getModifiedBy());

        return repo.save(existing);
    }

    // ================= DELETE USER =================
    public void deleteUser(Long id) {

        User user = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        repo.delete(user);
    }
}