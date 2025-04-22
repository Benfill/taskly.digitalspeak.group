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
		@NotBlank
		private String name;
		private String description;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Response {
		private UUID id;
		private String name;
		private String description;
		private String apiKey;
		private boolean active;
		private Instant createdAt;
		private Set<RoleDTOs.SimpleResponse> roles;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ApiKeyResponse {
		private String apiKey;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class UpdateRequest {
		private String description;
		private Boolean active;
	}
}