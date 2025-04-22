package com.service.auth.model;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "applications")
public class Application {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(nullable = false, unique = true)
	private String name;

	private String description;

	@Column(unique = true)
	private String apiKey;

	@Builder.Default
	private boolean active = true;

	@Column(updatable = false)
	private Instant createdAt;

	private Instant updatedAt;

	@OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Role> roles = new HashSet<>();

	@PrePersist
	protected void onCreate() {
		this.createdAt = Instant.now();
		this.updatedAt = Instant.now();
		if (this.apiKey == null) {
			this.apiKey = UUID.randomUUID().toString();
		}
	}

	@PreUpdate
	protected void onUpdate() {
		this.updatedAt = Instant.now();
	}

	public void addRole(Role role) {
		roles.add(role);
		role.setApplication(this);
	}

	public void removeRole(Role role) {
		roles.remove(role);
		role.setApplication(null);
	}
}