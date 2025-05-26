package com.service.auth.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.auth.model.Application;
import com.service.auth.model.Role;
import com.service.auth.model.User;
import com.service.auth.model.UserRole;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
	List<UserRole> findByUserId(UUID userId);

	List<UserRole> findByUserIdAndApplicationId(UUID userId, UUID applicationId);

	Optional<UserRole> findByUserIdAndRoleId(UUID userId, UUID roleId);

	boolean existsByUserIdAndRoleId(UUID userId, UUID roleId);

	void deleteByUserIdAndRoleId(UUID userId, UUID roleId);

	Optional<UserRole> findByUserAndRoleAndApplication(User user, Role role, Application application);
}
