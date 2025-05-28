package group.digitalspeak.taskly.model.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "workspace_members")
public class WorkspaceMember extends BaseEntity {
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "user_id", nullable = false)
	@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
	@Fetch(FetchMode.JOIN)
	private User user;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "workspace_id", nullable = false)
	@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
	@Fetch(FetchMode.JOIN)
	private Workspace workspace;

	@Column(name = "role", nullable = false)
	@Enumerated(EnumType.STRING)
	private WorkspaceRole role;

	@Column(name = "joined_at")
	private LocalDateTime joinedAt;

	public UUID getUserId() {
		return user != null ? user.getId() : null;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public User getUser() {
		return this.user;
	}

	public void setWorkspace(Workspace workspace) {
		this.workspace = workspace;
	}

	public Workspace getWorkspace() {
		return this.workspace;
	}

	public void setRole(WorkspaceRole role) {
		this.role = role;
	}

	public WorkspaceRole getRole() {
		return this.role;
	}

	public void setJoinedAt(LocalDateTime joinedAt) {
		this.joinedAt = joinedAt;
	}

	public LocalDateTime getJoinedAt() {
		return this.joinedAt;
	}
}
