package group.digitalspeak.taskly.model.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "statuses")
public class Status extends BaseEntity {
	@Column(name = "name", nullable = false)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	@Column(name = "color")
	private String color;

	@Column(name = "is_default")
	private Boolean isDefault;

	@Column(name = "order_index")
	private Integer orderIndex;

	@JsonBackReference("status-task-types")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "type_id", nullable = false)
	private TaskType type;

	@JsonBackReference("space-statuses")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "space_id", nullable = false)
	private Space space;
}
