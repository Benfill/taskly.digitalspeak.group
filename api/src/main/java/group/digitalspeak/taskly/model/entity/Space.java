package group.digitalspeak.taskly.model.entity;

import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "spaces")
@Data
public class Space extends BaseEntity {
	@Column(name = "name", nullable = false)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	@Column(name = "color")
	private String color;

	@Column(name = "is_private")
	private Boolean isPrivate;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "enabled_features", columnDefinition = "json")
	private List<String> enabledFeatures;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "settings", columnDefinition = "json")
	private Map<String, Object> settings;

	// In Space entity
	@JsonBackReference("space-workspace")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "workspace_id", nullable = false)
	private Workspace workspace;

	@JsonManagedReference("space-lists")
	@OneToMany(mappedBy = "space", cascade = CascadeType.ALL)
	private List<TaskList> lists;

	@JsonManagedReference("space-folders")
	@OneToMany(mappedBy = "space", cascade = CascadeType.ALL)
	private List<Folder> folders;

	@JsonManagedReference("space-statuses")
	@OneToMany(mappedBy = "space", cascade = CascadeType.ALL)
	private List<Status> statuses;

	@JsonManagedReference("space-customFields")
	@OneToMany(mappedBy = "space", cascade = CascadeType.ALL)
	private List<CustomField> customFields;
}