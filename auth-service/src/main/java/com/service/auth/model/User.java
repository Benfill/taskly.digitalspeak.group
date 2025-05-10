package com.service.auth.model;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User implements UserDetails {
	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "email", nullable = false, unique = true)
	@NotBlank(message = "email is required")
	@Email(message = "invalid email format")
	private String email;

	@Column(name = "username", unique = true)
	private String username;

	@NotBlank(message = "first name is required")
	@Column(name = "first_name")
	private String firstName;
	@Column(name = "last_name")
	private String lastName;

	// Map to profile_picture_url in auth service
	@Column(name = "profile_picture")
	private String profilePictureUrl;

	@Column(name = "password", nullable = false)
	@NotBlank(message = "password is required")
	private String password;

	@Column(name = "is_verified")
	private boolean isVerified;

	// Authentication fields
	@Column(name = "enabled")
	private boolean enabled = true;

	@Column(name = "using_2fa")
	private boolean using2FA = false;

	@Column(name = "secret_2fa")
	private String secret2FA;

	@Column(updatable = false)
	private Instant createdAt;

	private Instant updatedAt;

	@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<UserRole> userRoles;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return Collections.emptyList();
	}

	@Override
	public String getUsername() {
		return email;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@PrePersist
	protected void onCreate() {
		createdAt = Instant.now();
		updatedAt = Instant.now();
	}

	@PreUpdate
	protected void onUpdate() {
		updatedAt = Instant.now();
	}

	@Override
	public String getPassword() {
		return this.password;
	}
}
