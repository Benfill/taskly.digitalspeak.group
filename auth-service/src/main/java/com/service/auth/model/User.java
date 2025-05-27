package com.service.auth.model;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@EqualsAndHashCode(callSuper = false)
@Table(name = "users")
public class User extends BaseEntity implements UserDetails {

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
	@Builder.Default
	private boolean enabled = true;
	@Builder.Default
	@Column(name = "using_2fa")
	private boolean using2FA = false;

	@Column(name = "secret_2fa")
	private String secret2FA;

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

	@Override
	public String getPassword() {
		return this.password;
	}
}
