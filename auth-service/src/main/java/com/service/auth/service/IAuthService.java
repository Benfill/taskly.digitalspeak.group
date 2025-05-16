package com.service.auth.service;

import java.util.UUID;

import com.service.auth.dto.AuthDTOs;

public interface IAuthService {
	AuthDTOs.AuthResponse authenticateUser(AuthDTOs.LoginRequest request);

	AuthDTOs.UserResponse registerUser(AuthDTOs.RegisterRequest request);

	void requestPasswordReset(String email);

	void resetPassword(String token, String newPassword);

	UUID getCurrentUserId();

	UUID validateToken(String token);
}
