package com.service.auth.seeder;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.service.auth.model.Application;
import com.service.auth.model.Role;
import com.service.auth.model.User;
import com.service.auth.model.UserRole;
import com.service.auth.repository.ApplicationRepository;
import com.service.auth.repository.RoleRepository;
import com.service.auth.repository.UserRepository;
import com.service.auth.repository.UserRoleRepository;

@Component
public class AdminUserSeeder extends BaseSeeder {

	@Autowired
	private ApplicationRepository applicationRepository;
	@Autowired
	private RoleRepository roleRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private UserRoleRepository userRoleRepository;
	@Autowired
	private PasswordEncoder passwordEncoder; // Inject PasswordEncoder

	@Value("${auth.admin.email:}")
	private String adminEmail;
	@Value("${auth.admin.password:}")
	private String adminPassword;

	@Override
	@Transactional // Ensure the entire seeding process for the admin user is transactional
	public void seed() {
		if (!shouldRun()) {
			return;
		}

		final String appName = "Taskly";
		final String adminRoleName = "ROLE_ADMIN";

		// 1. Ensure "Taskly" Application exists
		Application tasklyApp = applicationRepository.findByName(appName).orElseGet(() -> {
			Application newApp = Application.builder().name(appName).description("Taskly application").active(true)
					.build();
			applicationRepository.save(newApp);
			System.out.println("Seeded: Taskly Application created.");
			return newApp;
		});

		// 2. Ensure "TASKLY_ADMIN" Role exists for "Taskly" Application
		Role adminRole = roleRepository.findByApplicationNameAndRoleName(tasklyApp.getName(), adminRoleName)
				.orElseGet(() -> {
					Role newRole = Role.builder().name(adminRoleName)
							.description("Administrator role for Taskly application").application(tasklyApp).build();
					roleRepository.save(newRole);
					System.out.println("Seeded: Role '" + adminRoleName + "' for Taskly application created.");
					return newRole;
				});

		// 3. Create or find the Admin User
		Optional<User> existingAdminUser = userRepository.findByEmail(adminEmail);
		User adminUser;

		if (existingAdminUser.isEmpty()) {
			adminUser = User.builder().email(adminEmail).username("taskly_admin") // Optional: a username
					.firstName("Taskly").lastName("Admin").password(passwordEncoder.encode(adminPassword)) // Encode the
																											// password!
					.isVerified(true) // Assuming admin is verified by default
					.enabled(true).build();
			userRepository.save(adminUser);
			System.out.println("Seeded: Admin user '" + adminEmail + "' created.");
		} else {
			adminUser = existingAdminUser.get();
			System.out.println("Seeder: Admin user '" + adminEmail + "' already exists.");
		}

		// 4. Assign "TASKLY_ADMIN" Role to the Admin User for "Taskly" Application
		Optional<UserRole> existingUserRole = userRoleRepository.findByUserAndRoleAndApplication(adminUser, adminRole,
				tasklyApp);

		if (existingUserRole.isEmpty()) {
			UserRole userRole = UserRole.builder().user(adminUser).role(adminRole).application(tasklyApp).build();
			userRoleRepository.save(userRole);
			System.out.println("Seeded: Admin user assigned '" + adminRoleName + "' role for Taskly application.");
		} else {
			System.out.println("Seeder: Admin user already has '" + adminRoleName + "' role for Taskly application.");
		}
	}

	@Override
	public boolean shouldRun() {
		if (adminEmail.isBlank() || adminPassword.isBlank()) {
			return false;
		}
		// This seeder should run if the admin user does not exist
		return userRepository.findByEmail(adminEmail).isEmpty();
	}
}