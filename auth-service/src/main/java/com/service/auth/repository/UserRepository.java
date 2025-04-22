package com.service.auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.service.auth.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

	@Query("SELECT u FROM User u LEFT JOIN FETCH u.userRoles WHERE u.email = :email")
	Optional<User> findByEmailWithRoles(String email);

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

	@Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email AND u.enabled = true")
	boolean isActiveUser(String email);
}