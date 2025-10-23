package com.ci.medhead.scheduler;

import java.time.LocalDateTime;
import com.ci.medhead.service.ServicePatient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RemoveOldPatient {

	private final ServicePatient servicePatient;

	RemoveOldPatient(ServicePatient servicePatient) {
		this.servicePatient = servicePatient;
	};

	@Scheduled(cron = "0 0 0 * * ?") // Every day at midnight
	public void removeOldPatients() {
		// Logic to remove patients not seen since 14 days
		System.out.println("Removing old patients from the database...");
		servicePatient.removePatientsNotSeenSince(LocalDateTime.now().minusDays(14));
	}
}
