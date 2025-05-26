package com.service.auth.seeder;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.service.auth.model.Application;
import com.service.auth.repository.ApplicationRepository;

@Component
public class AppSeeder extends BaseSeeder {

	private final ApplicationRepository applicationRepository;

	public AppSeeder(ApplicationRepository applicationRepository) {
		this.applicationRepository = applicationRepository;
	}

	@Override
	public void seed() {
		if (!shouldRun()) {
			return;
		}

		final String appName = "Taskly";
		Optional<Application> existingApp = applicationRepository.findByName(appName);

		if (existingApp.isEmpty()) {
			Application app = Application.builder().name(appName).description("Taskly application").active(true)
					.build();
			applicationRepository.save(app);
			System.out.println("Seeded: Taskly Application created.");
		} else {
			System.out.println("Seeder: Taskly Application already exists.");
		}
	}

	@Override
	public boolean shouldRun() {
		return applicationRepository.findByName("Taskly").isEmpty();
	}
}