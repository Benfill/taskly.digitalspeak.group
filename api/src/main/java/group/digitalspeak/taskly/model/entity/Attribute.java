package group.digitalspeak.taskly.model.entity;

import group.digitalspeak.taskly.model.entity.enums.EAttributeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "spaces")
public class Attribute extends BaseEntity {
	@Column(name = "name", nullable = false)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(name = "type", nullable = false)
	@NotBlank(message = "type is required")
	@NotNull(message = "type is required")
	private EAttributeType type;
}
