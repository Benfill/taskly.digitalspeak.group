package com.service.auth.service.impl;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.service.auth.dto.AuthDTOs;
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

		String token = jwtTokenProvider.generateToken(authentication);
		Date expiration = jwtTokenProvider.getExpirationDateFromToken(token);

		return AuthDTOs.AuthResponse.builder().token(token).expiresAt(expiration.toInstant()).build();
	}

	@Override
	public AuthDTOs.UserResponse registerUser(AuthDTOs.RegisterRequest request) {
		User user = userMapper.toEntity(request);
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		User savedUser = userRepository.save(user);
		return userMapper.toDto(savedUser);
	}
}