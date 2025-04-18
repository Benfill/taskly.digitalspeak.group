package group.digitalspeak.taskly.model.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import group.digitalspeak.taskly.model.entity.enums.ETaskStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "tasks")
public class Task extends BaseEntity {
	@Column(name = "title", nullable = false)
	@NotBlank(message = "title is required")
	@NotNull(message = "title is required")
	private String title;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	@NotBlank(message = "status is required")
	@NotNull(message = "status is required")
	private ETaskStatus status;

	@JsonBackReference
	@ManyToOne
	@JoinColumn(name = "space_id", nullable = false)
	private Space space;

	@JsonManagedReference
	@OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
	private List<TaskAttribute> attributes;

}
