
package com.example.demo.controllers;

import com.example.demo.dto.LoginDto;
import com.example.demo.dto.ProfileResponseDto;
import com.example.demo.dto.ProfileUpdateDto;
import com.example.demo.models.User;
import com.example.demo.repositories.UserRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin
public class UserController {

    @Autowired
    UserRepo userRepo;

    // SIGNUP
    @PostMapping("/register")
    public String register(@RequestBody User user) {

        user.setId(null); // never let signup overwrite an existing account
        user.setCreatedAt(java.time.LocalDateTime.now());
        userRepo.save(user);

        return "Registered Successfully";
    }

    // LOGIN
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginDto loginDto) {

        Map<String, Object> response = new HashMap<>();

        User user = userRepo.findByUsername(loginDto.getUsername());

        if (user == null ||
                !user.getPassword().equals(loginDto.getPassword())) {

            response.put("message", "Invalid username or password");
            return response;
        }

        response.put("message", "Login Successful");
        response.put("userId", user.getId());
        response.put("username", user.getUsername());

        return response;
    }

    // GET PROFILE
    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getProfile(@PathVariable Integer userId) {

        User user = userRepo.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        ProfileResponseDto response = new ProfileResponseDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getBio(),
                user.getBackgroundTheme(),
                user.getCreatedAt(),
                user.getSkills()
        );

        return ResponseEntity.ok(response);
    }

    // UPDATE PROFILE
    @PutMapping("/profile/{userId}")
    public ResponseEntity<?> updateProfile(
            @PathVariable Integer userId,
            @RequestBody ProfileUpdateDto dto) {

        User user = userRepo.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        if (dto.getFullName() == null || dto.getFullName().isBlank()
                || dto.getUsername() == null || dto.getUsername().isBlank()
                || dto.getEmail() == null || dto.getEmail().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Name, username and email are required");
        }

        User existingUsername = userRepo.findByUsername(dto.getUsername());

        if (existingUsername != null &&
                !existingUsername.getId().equals(userId)) {

            return ResponseEntity.badRequest()
                    .body("Username already exists");
        }

        User existingEmail = userRepo.findByEmail(dto.getEmail());

        if (existingEmail != null &&
                !existingEmail.getId().equals(userId)) {

            return ResponseEntity.badRequest()
                    .body("Email already exists");
        }

        user.setFullName(dto.getFullName());
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setBio(dto.getBio());

        User updatedUser = userRepo.save(user);

        ProfileResponseDto response = new ProfileResponseDto(
                updatedUser.getId(),
                updatedUser.getUsername(),
                updatedUser.getEmail(),
                updatedUser.getFullName(),
                updatedUser.getBio(),
                updatedUser.getBackgroundTheme(),
                updatedUser.getCreatedAt(),
                updatedUser.getSkills()
        );

        return ResponseEntity.ok(response);
    }
}
