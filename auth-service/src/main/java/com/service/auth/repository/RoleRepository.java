package com.service.auth.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.service.auth.model.Application;
import com.service.auth.model.Role;

public interface RoleRepository extends JpaRepository<Role, UUID> {

	@Query("SELECT r FROM Role r WHERE r.application.name = :applicationName AND r.name = :roleName")
	Optional<Role> findByApplicationNameAndRoleName(String applicationName, String roleName);

	@Query("SELECT r FROM Role r JOIN FETCH r.application WHERE r.application.id = :applicationId")
	List<Role> findByApplicationId(UUID applicationId);

	@Query("SELECT r FROM Role r JOIN FETCH r.application WHERE r.application.name = :applicationName")
	List<Role> findByApplicationName(String applicationName);

	boolean existsByApplicationAndName(Application application, String name);
}