package group.digitalspeak.taskly.model.entity;

import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
public class User extends BaseEntity {
	@Column(name = "email", nullable = false, unique = true)
	@NotBlank(message = "email is required")
	@Email(message = "invalid email format")
	private String email;

	@Column(name = "username", unique = true)
	private String username;

	@Column(name = "full_name")
	private String fullName;

	@Column(name = "profile_picture")
	private String profilePicture;

	@Column(name = "password_hash", nullable = false)
	@NotBlank(message = "password is required")
	private String passwordHash;

	@Column(name = "is_verified")
	private Boolean isVerified;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "preferences", columnDefinition = "json")
	private Map<String, Object> preferences;

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
	private List<WorkspaceMember> workspaceMemberships;
}