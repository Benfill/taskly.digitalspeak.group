package group.digitalspeak.taskly.model.entity;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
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
	private boolean enabled = true;

	@Column(name = "using_2fa")
	private boolean using2FA = false;

	@Column(name = "secret_2fa")
	private String secret2FA;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "preferences", columnDefinition = "json")
	private Map<String, Object> preferences;

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
	private List<WorkspaceMember> workspaceMemberships;

	// UserDetails implementation
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return Collections.emptyList();
	}

	@Override
	public String getUsername() {
		return this.email;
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
	public boolean isEnabled() {
		return this.enabled;
	}
}
