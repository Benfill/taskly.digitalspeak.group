package com.service.auth.seeder;

import java.util.List;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeederListener implements ApplicationListener<ContextRefreshedEvent> {

	private final List<BaseSeeder> seeders;
	private boolean alreadySeeded = false; // To prevent multiple runs in a dev environment

	public DatabaseSeederListener(List<BaseSeeder> seeders) {
		this.seeders = seeders;
	}

	@Override
	public void onApplicationEvent(ContextRefreshedEvent event) {
		if (alreadySeeded) {
			return;
		}

		// Execute seeders in a specific order if dependencies exist
		seeders.stream().filter(seeder -> seeder instanceof AppSeeder).findFirst().ifPresent(BaseSeeder::seed);

		seeders.stream().filter(seeder -> seeder instanceof RolesSeeder).findFirst().ifPresent(BaseSeeder::seed);

		seeders.stream().filter(seeder -> seeder instanceof AdminUserSeeder).findFirst().ifPresent(BaseSeeder::seed);

		alreadySeeded = true;
	}
}