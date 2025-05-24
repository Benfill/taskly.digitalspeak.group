package group.digitalspeak.taskly.model.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;

import group.digitalspeak.taskly.model.entity.enums.Priority;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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
@Table(name = "tasks")
public class Task extends BaseEntity {
	@Column(name = "name", nullable = false)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	@Column(name = "description", columnDefinition = "TEXT")
	private String description;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "status_id")
	private Status status;

	@Column(name = "priority")
	@Enumerated(EnumType.STRING)
	private Priority priority;

	@Column(name = "due_date")
	private LocalDateTime dueDate;

	@Column(name = "start_date")
	private LocalDateTime startDate;

	@Column(name = "time_estimate")
	private Long timeEstimate;

	@Column(name = "is_public")
	private Boolean isPublic;

	@JsonBackReference("task-lists")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "list_id", nullable = false)
	private TaskList taskList;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "parent_id", nullable = true)
	private Task parent;

	@JsonBackReference("task-types")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "type_id", nullable = false)
	private TaskType type;

	@OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
	private List<Task> subtasks;

	@ManyToMany
	@JoinTable(name = "task_assignees", joinColumns = @JoinColumn(name = "task_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
	private List<User> assignees;

	@OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
	private List<Comment> comments;

	@OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
	private List<TimeTracking> timeTrackings;

	@OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
	private List<CustomFieldValue> customFieldValues;

	@ManyToMany
	@JoinTable(name = "task_tags", joinColumns = @JoinColumn(name = "task_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
	private List<Tag> tags;
}
