package com.service.auth.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ApplicationDTOs {

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class CreateRequest {
		@NotBlank(message = "Application name is required")
		private String name;

		private String description;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class UpdateRequest {
		private String name;
		private String description;
		private Boolean active;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Response {
		private UUID id;
		private String name;
		private String description;
		private boolean active;
		private Instant createdAt;
		private Instant updatedAt;
		private Set<RoleDTOs.SimpleResponse> roles;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ApiKeyResponse {
		private String apiKey;
	}
}