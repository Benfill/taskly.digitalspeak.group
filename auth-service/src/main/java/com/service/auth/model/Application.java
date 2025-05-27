package com.service.auth.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@EqualsAndHashCode(callSuper = false)
@Table(name = "applications")
public class Application extends BaseEntity {

	@Column(nullable = false, unique = true)
	private String name;

	private String description;

	@Column(unique = true)
	private String apiKey;

	@Builder.Default
	private boolean active = true;

	@OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Role> roles = new HashSet<>();

	public void addRole(Role role) {
		roles.add(role);
		role.setApplication(this);
	}

	public void removeRole(Role role) {
		roles.remove(role);
		role.setApplication(null);
	}
}