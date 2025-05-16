package com.service.auth.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.auth.dto.AuthDTOs;
import com.service.auth.service.impl.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")

public class AuthController {
	@Autowired
	private AuthService authService;

	@PostMapping("/login")
	public ResponseEntity<AuthDTOs.AuthResponse> login(@Valid @RequestBody AuthDTOs.LoginRequest request) {
		return ResponseEntity.ok(authService.authenticateUser(request));
	}

	@PostMapping("/register")
	public ResponseEntity<AuthDTOs.UserResponse> register(@Valid @RequestBody AuthDTOs.RegisterRequest request) {
		return ResponseEntity.ok(authService.registerUser(request));
	}

	@GetMapping("/me")
	public ResponseEntity<UUID> getCurrentUserId() {
		return ResponseEntity.ok(authService.getCurrentUserId());
	}

	@GetMapping("/validate-token")
	public ResponseEntity<UUID> validateToken(@RequestHeader("Authorization") String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			throw new RuntimeException("Invalid authorization header");
		}

		String token = authHeader.substring(7);
		UUID userId = authService.validateToken(token);
		return ResponseEntity.ok(userId);
	}
}