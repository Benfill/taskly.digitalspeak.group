package com.service.auth.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.service.auth.dto.ApplicationDTOs;
import com.service.auth.exception.DuplicateResourceException;
import com.service.auth.exception.ResourceNotFoundException;
import com.service.auth.mapper.ApplicationMapper;
import com.service.auth.model.Application;
import com.service.auth.repository.ApplicationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicationService {

	private final ApplicationRepository applicationRepository;
	private final ApplicationMapper applicationMapper;

	@Transactional
	public ApplicationDTOs.Response createApplication(ApplicationDTOs.CreateRequest request) {
		if (applicationRepository.existsByName(request.getName())) {
			throw new DuplicateResourceException("Application with this name already exists");
		}

		Application application = applicationMapper.toEntity(request);
		Application savedApplication = applicationRepository.save(application);
		return applicationMapper.toDto(savedApplication);
	}

	@Transactional(readOnly = true)
	public ApplicationDTOs.Response getApplicationById(UUID id) {
		return applicationRepository.findById(id).map(applicationMapper::toDto)
				.orElseThrow(() -> new ResourceNotFoundException("Application not found"));
	}

	@Transactional(readOnly = true)
	public ApplicationDTOs.Response getApplicationByName(String name) {
		return applicationRepository.findByName(name).map(applicationMapper::toDto)
				.orElseThrow(() -> new ResourceNotFoundException("Application not found"));
	}

	@Transactional(readOnly = true)
	public List<ApplicationDTOs.Response> getAllApplications() {
		return applicationRepository.findAll().stream().map(applicationMapper::toDto).toList();
	}

	@Transactional
	public ApplicationDTOs.Response updateApplication(UUID id, ApplicationDTOs.UpdateRequest request) {
		Application application = applicationRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Application not found"));

		applicationMapper.updateFromDto(request, application);
		Application updatedApplication = applicationRepository.save(application);
		return applicationMapper.toDto(updatedApplication);
	}

	@Transactional
	public ApplicationDTOs.ApiKeyResponse regenerateApiKey(UUID id) {
		Application application = applicationRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Application not found"));

		application.setApiKey(UUID.randomUUID().toString());
		Application updated = applicationRepository.save(application);
		return new ApplicationDTOs.ApiKeyResponse(updated.getApiKey());
	}

	@Transactional
	public void deleteApplication(UUID id) {
		if (!applicationRepository.existsById(id)) {
			throw new ResourceNotFoundException("Application not found");
		}
		applicationRepository.deleteById(id);
	}
}