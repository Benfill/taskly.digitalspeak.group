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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "folders")
public class Folder extends BaseEntity {
	@Column(name = "name", nullable = false)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	@Column(name = "is_hidden")
	private Boolean isHidden;

	@JsonBackReference("space-folders")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "space_id", nullable = false)
	private Space space;

	@JsonManagedReference("task-list-folder")
	@OneToMany(mappedBy = "folder", cascade = CascadeType.ALL)
	private List<TaskList> lists;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "settings", columnDefinition = "json")
	private Map<String, Object> settings;

	@JsonBackReference("folder-parent")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "parent_id", nullable = true)
	private Folder parent;

	@OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
	private List<Folder> subfolders;
}
