package group.digitalspeak.taskly.model.entity;

import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonBackReference;

import group.digitalspeak.taskly.model.entity.enums.FieldTypeEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "custom_fields")
public class CustomField extends BaseEntity {
	@Column(name = "name", nullable = false)
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	@Column(name = "type", nullable = false)
	@Enumerated(EnumType.STRING)
	private FieldTypeEnum type;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "default_value", columnDefinition = "json")
	private Object defaultValue;

	@Column(name = "required")
	private Boolean required;

	@Column(name = "hidden")
	private Boolean hidden;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "options", columnDefinition = "json")
	private List<Map<String, Object>> options;

	@JsonBackReference("space-customFields")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "space_id", nullable = false)
	private Space space;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "settings", columnDefinition = "json")
	private Map<String, Object> settings;
}