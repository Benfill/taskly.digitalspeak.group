package com.service.auth.dto;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
		@NotNull(message = "email is required")
		@NotBlank(message = "email is required")
		private String email;
		@NotNull(message = "password is required")
		@NotBlank(message = "password is required")
		private String password;
		private UUID applicationId;
	}

	@Builder
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
	@Setter
	public static class RegisterRequest {
		@NotNull(message = "email is required")
		@NotBlank(message = "email is required")
		private String email;
		@NotNull(message = "password is required")
		@NotBlank(message = "password is required")
		private String password;
		@NotNull(message = "first name is required")
		@NotBlank(message = "first name is required")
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