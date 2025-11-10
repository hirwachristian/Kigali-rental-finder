package com.christian.kigali.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.christian.kigali.model.User;
import com.christian.kigali.repository.UserRepository;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;

    @Value("${file.upload-dir:uploads/}")
    private String uploadDir;

    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        return userRepository.save(user);
    }

    public Optional<User> login(String email, String password) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user;
        }
        return Optional.empty();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // NEW METHODS FOR PROFILE MANAGEMENT

    public User updateProfile(Long userId, String name, String bio, MultipartFile profilePicture) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (name != null && !name.trim().isEmpty()) {
            user.setName(name.trim());
        }

        if (bio != null) {
            user.setBio(bio.trim());
        }

        if (profilePicture != null && !profilePicture.isEmpty()) {
            String fileName = saveProfilePicture(profilePicture);
            user.setProfilePicture("/uploads/" + fileName);
        }

        return userRepository.save(user);
    }

    private String saveProfilePicture(MultipartFile profilePicture) throws IOException {
        String fileName = "profile_" + UUID.randomUUID().toString() + "_" + profilePicture.getOriginalFilename();
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(profilePicture.getInputStream(), filePath);

        return fileName;
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    // Method to get user with properties (for dashboard)
    public Optional<User> getUserWithProperties(Long id) {
        return userRepository.findById(id);
    }
}