package com.service.auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.service.auth.model.Application;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {

	Optional<Application> findByName(String name);

	Optional<Application> findByApiKey(String apiKey);

	@Query("SELECT a FROM Application a LEFT JOIN FETCH a.roles WHERE a.id = :id")
	Optional<Application> findByIdWithRoles(UUID id);

	@Query("SELECT a FROM Application a LEFT JOIN FETCH a.roles WHERE a.name = :name")
	Optional<Application> findByNameWithRoles(String name);

	boolean existsByName(String name);

}