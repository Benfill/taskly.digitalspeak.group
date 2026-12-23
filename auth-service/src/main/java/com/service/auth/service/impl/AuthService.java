package com.service.auth.service.impl;

import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.service.auth.dto.AuthDTOs;
import com.service.auth.exception.ResourceNotFoundException;
import com.service.auth.mapper.UserMapper;
import com.service.auth.model.User;
import com.service.auth.repository.UserRepository;
import com.service.auth.security.service.JwtTokenProvider;
import com.service.auth.service.IAuthService;

@Service
public class AuthService implements IAuthService {
	@Autowired
	private AuthenticationManager authenticationManager;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private JwtTokenProvider jwtTokenProvider;
	@Autowired
	private UserMapper userMapper;

	@Override
	public AuthDTOs.AuthResponse authenticateUser(AuthDTOs.LoginRequest request) {
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
		SecurityContextHolder.getContext().setAuthentication(authentication);

		UUID applicationId = request.getApplicationId() != null ? request.getApplicationId()
				: UUID.fromString("00000000-0000-0000-0000-000000000000");

		String token = jwtTokenProvider.generateToken(authentication, applicationId);
		Date expiration = jwtTokenProvider.getExpirationDateFromToken(token);

		return AuthDTOs.AuthResponse.builder().token(token).expiresAt(expiration.toInstant()).build();
	}

	@Override
	public AuthDTOs.UserResponse registerUser(AuthDTOs.RegisterRequest request) {
		User user = User.builder().email(request.getEmail()).password(passwordEncoder.encode(request.getPassword()))
				.firstName(request.getFirstName()).lastName(request.getLastName()).enabled(true).build();

		User savedUser = userRepository.save(user);
		return userMapper.toAuthResponseDto(savedUser);
	}

	@Override
	public void requestPasswordReset(String email) {

	}

	@Override
	public void resetPassword(String token, String newPassword) {

	}

	@Override
	public UUID getCurrentUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new IllegalStateException("No authenticated user found");
		}

		String email = authentication.getName();
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

		return user.getId();
	}

	@Override
	public UUID validateToken(String token) {
		if (!jwtTokenProvider.validateToken(token)) {
			throw new ResourceNotFoundException("Invalid token");
		}
		String email = jwtTokenProvider.getEmailFromToken(token);
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		if (!user.isEnabled()) {
			throw new DisabledException("Account is disabled");
		}

		return user.getId();
	}
}
