package com.service.auth.dto;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
public class AuthDTOs {
	@Builder
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
	@Setter
	public static class LoginRequest {
		@NotBlank
		private String email;
		@NotBlank
		private String password;
	}

	@Builder
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
	@Setter
	public static class RegisterRequest {
		@NotBlank
		private String email;
		@NotBlank
		private String password;
		private String firstName;
		private String lastName;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Builder
	@Getter
	@Setter
	public static class AuthResponse {
		private String token;
		private Instant expiresAt;
	}

	@Builder
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
	@Setter
	public static class UserResponse {
		private UUID id;
		private String email;
		private String firstName;
		private String lastName;
		private Instant createdAt;
	}
}