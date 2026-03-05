package com.noteapp.controller;

import com.noteapp.entity.User;
import com.noteapp.repository.UserRepository;
import com.noteapp.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // --- user registration ---
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            // check if the username already exists
            if (userRepository.existsByUsername(req.username())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Username already exists"));
            }

            // create new user
            User user = new User();
            user.setUsername(req.username());
            user.setEmail(req.email());
            user.setPassword(passwordEncoder.encode(req.password()));

            userRepository.save(user);

            return ResponseEntity.ok(ApiResponse.success(
                    Map.of("username", user.getUsername()),
                    "User registered successfully"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Registration failed: " + e.getMessage()));
        }
    }

    // --- user login ---
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            // authenticate user
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.username(), req.password())
            );

            // retrieve user and generate JWT token with userId
            User user = userRepository.findByUsername(req.username())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            String token = jwtService.generateToken(user.getId()); // Pass userId to JWT generation

            return ResponseEntity.ok(ApiResponse.success(
                    Map.of("token", token),
                    "Login successful"
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid username or password"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Login failed: " + e.getMessage()));
        }
    }

    // --- DTOs ---
    public record RegisterRequest(String username, String email, String password) {
    }

    public record LoginRequest(String username, String password) {
    }
}
