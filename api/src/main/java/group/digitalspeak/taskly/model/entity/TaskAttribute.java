package group.digitalspeak.taskly.model.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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
@Table(name = "task_attributes")
public class TaskAttribute {

	@JsonBackReference
	@ManyToOne
	@JoinColumn(name = "task_id", nullable = false)
	private Task task;

	@JsonManagedReference
	@OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
	private List<Attribute> attributes;

}
