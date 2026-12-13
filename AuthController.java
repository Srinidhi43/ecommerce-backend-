
package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.RegisterRequest;
import com.ecommerce.backend.dto.LoginRequest;
import com.ecommerce.backend.dto.AuthResponse;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.service.UserService;
import com.ecommerce.backend.service.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

        private final UserService userService;
        private final JwtService jwtService;

        public AuthController(
                        UserService userService,
                        JwtService jwtService) {
                this.userService = userService;
                this.jwtService = jwtService;
        }

        @PostMapping("/register")
        public ResponseEntity<String> register(
                        @Valid @RequestBody RegisterRequest request) {

                userService.registerUser(
                                request.getName(),
                                request.getEmail(),
                                request.getPassword());

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body("User registered successfully");
        }

        @PostMapping("/login")
        public ResponseEntity<AuthResponse> login(
                        @Valid @RequestBody LoginRequest request) {

                User user = userService.loginUser(
                                request.getEmail(),
                                request.getPassword());

                String token = jwtService.generateToken(user);

                return ResponseEntity.ok(
                                new AuthResponse(token, "Login successful"));
        }
}
