package group.digitalspeak.taskly.model.entity;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import group.digitalspeak.taskly.model.entity.enums.EAuthRole;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
class User extends BaseEntity {

	@Column(name = "name", nullable = false)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	@Column(name = "email", nullable = false)
	@NotBlank(message = "email is required")
	@NotNull(message = "email is required")
	private String email;

	@Column(name = "password", nullable = false)
	@NotBlank(message = "password is required")
	@NotNull(message = "password is required")
	private String password;

	@Enumerated(EnumType.STRING)
	@Column(name = "role", nullable = false)
	@NotBlank(message = "role is required")
	@NotNull(message = "role is required")
	private EAuthRole role;

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<UserWorkspace> workspaces = new ArrayList<>();

	@JsonManagedReference
	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
	private List<Task> tasks;
}