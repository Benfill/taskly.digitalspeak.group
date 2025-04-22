package com.service.auth.service;

import com.service.auth.dto.AuthDTOs;

public interface IAuthService {
	AuthDTOs.AuthResponse authenticateUser(AuthDTOs.LoginRequest request);

	AuthDTOs.UserResponse registerUser(AuthDTOs.RegisterRequest request);
}