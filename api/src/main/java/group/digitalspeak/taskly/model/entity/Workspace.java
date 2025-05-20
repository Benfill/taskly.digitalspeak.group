package group.digitalspeak.taskly.model.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "workspaces")
public class Workspace extends BaseEntity {
	@Column(name = "name", nullable = false, unique = true)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	@Column(name = "description")
	private String description;

	@Column(name = "color")
	private String color;

	@Column(name = "avatar")
	private String avatar;

	@Column(name = "creator_id", nullable = false)
	private UUID creatorId;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "settings", columnDefinition = "json")
	private Map<String, Object> settings;

	@JsonManagedReference("space-workspace")
	@OneToMany(mappedBy = "workspace", cascade = CascadeType.ALL)
	private List<Space> spaces;

	@OneToMany(mappedBy = "workspace", cascade = CascadeType.ALL)
	private List<WorkspaceMember> members;

	// Helper method to initialize the members list if it's null
	private List<WorkspaceMember> getMembers() {
		if (members == null) {
			members = new ArrayList<>();
		}
		return members;
	}

	public void setMembers(List<WorkspaceMember> members) {
		this.members = members;
	}

	public UUID getCreatorId() {
		return this.creatorId;
	}

	public void setCreatorId(UUID creatorId) {
		this.creatorId = creatorId;
	}

	public List<WorkspaceMember> addMember(UUID userId, WorkspaceRole role) {
		return getMembers();
	}

	public void removeMember(UUID userId) {
		// Implementation will be handled in the service layer
	}
}
