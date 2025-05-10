package com.service.auth.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.service.auth.dto.ApplicationDTOs;
import com.service.auth.service.impl.ApplicationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

	@Autowired
	private ApplicationService applicationService;

	@PostMapping
	@PreAuthorize("hasRole('SYSTEM_ADMIN')")
	public ResponseEntity<ApplicationDTOs.Response> createApplication(
			@Valid @RequestBody ApplicationDTOs.CreateRequest request) {
		ApplicationDTOs.Response response = applicationService.createApplication(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.getId())
				.toUri();
		return ResponseEntity.created(location).body(response);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'APP_ADMIN')")
	public ResponseEntity<ApplicationDTOs.Response> getApplication(@PathVariable UUID id) {
		return ResponseEntity.ok(applicationService.getApplicationById(id));
	}

	@GetMapping("/name/{name}")
	@PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'APP_ADMIN')")
	public ResponseEntity<ApplicationDTOs.Response> getApplicationByName(@PathVariable String name) {
		return ResponseEntity.ok(applicationService.getApplicationByName(name));
	}

	@GetMapping
	@PreAuthorize("hasRole('SYSTEM_ADMIN')")
	public ResponseEntity<List<ApplicationDTOs.Response>> getAllApplications() {
		return ResponseEntity.ok(applicationService.getAllApplications());
	}

	@PatchMapping("/{id}")
	@PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'APP_ADMIN')")
	public ResponseEntity<ApplicationDTOs.Response> updateApplication(@PathVariable UUID id,
			@Valid @RequestBody ApplicationDTOs.UpdateRequest request) {
		return ResponseEntity.ok(applicationService.updateApplication(id, request));
	}

	@PostMapping("/{id}/regenerate-api-key")
	@PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'APP_ADMIN')")
	public ResponseEntity<ApplicationDTOs.ApiKeyResponse> regenerateApiKey(@PathVariable UUID id) {
		return ResponseEntity.ok(applicationService.regenerateApiKey(id));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('SYSTEM_ADMIN')")
	public ResponseEntity<Void> deleteApplication(@PathVariable UUID id) {
		applicationService.deleteApplication(id);
		return ResponseEntity.noContent().build();
	}
}