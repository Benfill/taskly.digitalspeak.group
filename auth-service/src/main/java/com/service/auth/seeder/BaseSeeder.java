package com.service.auth.seeder;

import org.springframework.transaction.annotation.Transactional;

public abstract class BaseSeeder {

	/**
	 * The main method to execute the seeding logic. This method should be
	 * implemented by concrete seeder classes.
	 */
	@Transactional // Ensure transactions for seeding operations
	public abstract void seed();

	/**
	 * Checks if the seeder should run. This can be used to prevent re-seeding or to
	 * conditionally run seeders based on environment, etc.
	 *
	 * @return true if the seeder should run, false otherwise.
	 */
	public boolean shouldRun() {
		return true; // Default to always run, override in concrete seeders if needed
	}
}