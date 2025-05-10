package com.service.auth.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class RoleDTOs {

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class CreateRequest {
		@NotNull(message = "Application ID is required")
		private UUID applicationId;

		@NotBlank(message = "Role name is required")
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
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Response {
		private UUID id;
		private UUID applicationId;
		private String applicationName;
		private String name;
		private String description;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SimpleResponse {
		private UUID id;
		private String name;
		private String description;
	}
}