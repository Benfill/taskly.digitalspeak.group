package com.service.auth.seeder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.service.auth.model.Application;
import com.service.auth.model.Role;
import com.service.auth.repository.ApplicationRepository;
import com.service.auth.repository.RoleRepository;

@Component
public class RolesSeeder extends BaseSeeder {

	@Autowired
	private ApplicationRepository applicationRepository;
	@Autowired
	private RoleRepository roleRepository;

	@Override
	public void seed() {
		if (!shouldRun()) {
			return;
		}

		Optional<Application> adminAppOptional = applicationRepository.findByName("Taskly");

		if (adminAppOptional.isPresent()) {
			Application adminApp = adminAppOptional.get();
			List<String> rolesToSeed = Arrays.asList("ROLE_ADMIN", "ROLE_DEVELOPER", "ROLE_MEMBER", "ROLE_VIEWER");

			for (String roleName : rolesToSeed) {
				if (roleRepository.findByApplicationNameAndRoleName(adminApp.getName(), roleName).isEmpty()) {
					Role role = Role.builder().name(roleName)
							.description(
									"Role for " + roleName.toLowerCase().replace("_", " ") + " in Taskly application")
							.application(adminApp).build();
					roleRepository.save(role);
					System.out.println("Seeded: Role '" + roleName + "' for Taskly application created.");
				} else {
					System.out.println("Seeder: Role '" + roleName + "' for Taskly application already exists.");
				}
			}
		} else {
			System.out.println("Seeder: Taskly Application not found. Skipping roles seeding.");
		}
	}

	@Override
	public boolean shouldRun() {
		Optional<Application> appOptional = applicationRepository.findByName("Taskly");
		if (appOptional.isEmpty()) {
			return false; // Cannot seed roles if Admin app doesn't exist
		}
		Application app = appOptional.get();
		// Check if any of the core roles exist for the Admin application
		return roleRepository.findByApplicationNameAndRoleName(app.getName(), "ROLE_ADMIN").isEmpty()
				|| roleRepository.findByApplicationNameAndRoleName(app.getName(), "ROLE_USER").isEmpty()
				|| roleRepository.findByApplicationNameAndRoleName(app.getName(), "ROLE_VIEWER").isEmpty();
	}
}