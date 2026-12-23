package group.digitalspeak.taskly.model.entity;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "task-types")
public class TaskType extends BaseEntity {
	@Column(name = "name", nullable = false)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;
	@Column(name = "color")
	private String color;

	@Column(name = "is_default")
	private Boolean isDefault;

	/** Task types are shared, so only their creator may change them. */
	@Column(name = "creator_id")
	private UUID creatorId;
}
