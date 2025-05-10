package com.service.auth.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class UserDTOs {

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class RegisterRequest {
		@NotBlank(message = "Email is required")
		@Email(message = "Email should be valid")
		private String email;

		@NotBlank(message = "Password is required")
		@Size(min = 8, message = "Password must be at least 8 characters long")
		private String password;

		private String firstName;
		private String lastName;
		private String profilePictureUrl;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class UpdateRequest {
		private String firstName;
		private String lastName;
		private String profilePictureUrl;
		private Boolean enabled;
		private Boolean using2FA;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class UpdatePasswordRequest {
		@NotBlank(message = "Current password is required")
		private String currentPassword;

		@NotBlank(message = "New password is required")
		@Size(min = 8, message = "Password must be at least 8 characters long")
		private String newPassword;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Response {
		private UUID id;
		private String email;
		private String firstName;
		private String lastName;
		private String profilePictureUrl;
		private boolean enabled;
		private boolean using2FA;
		private Instant createdAt;
		private Instant updatedAt;
		private Set<UserRoleDTOs.Response> userRoles;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class LoginRequest {
		@NotBlank(message = "Email is required")
		@Email(message = "Email should be valid")
		private String email;

		@NotBlank(message = "Password is required")
		private String password;

		private String twoFactorCode;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class TokenResponse {
		private String accessToken;
		private String refreshToken;
		private boolean requiresTwoFactor;
	}
}