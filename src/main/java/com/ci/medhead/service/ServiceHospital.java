package com.ci.medhead.service;

import static com.ci.medhead.model.dao.Specialty.CARDIOLOGY;
import static com.ci.medhead.model.dao.Specialty.DIAGNOSTICS;
import static com.ci.medhead.model.dao.Specialty.IMMUNOLOGY;
import static com.ci.medhead.model.dao.Specialty.NEUROPATHOLOGY;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dto.DTOHospital;
import com.ci.medhead.repository.RepositoryHospital;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class ServiceHospital extends GenericServiceImpl<DTOHospital, Hospital, Long> {

	@PostConstruct
	public void seed() {
		if (repository.count() == 0) {
			repository.save(Hospital.builder()
				.name("Hôpital Fred Brooks")
				.lat(48.8566)
				.lon(2.3522) // Paris (exemple)
				.specialties(Set.of(CARDIOLOGY, IMMUNOLOGY))
				.availableBeds(200)
				.build());
			repository.save(Hospital.builder()
				.name("Hôpital Julia Crusher")
				.lat(48.85)
				.lon(2.35)
				.specialties(Set.of(CARDIOLOGY))
				.availableBeds(0)
				.build());
			repository.save(Hospital.builder()
				.name("Hôpital Beverly Bashir")
				.lat(48.90)
				.lon(2.40)
				.specialties(Set.of(IMMUNOLOGY, NEUROPATHOLOGY, DIAGNOSTICS))
				.availableBeds(400)
				.build());
		}
	}

	public ServiceHospital(RepositoryHospital repositoryHospital) {
		super(repositoryHospital,
			hospital -> DTOHospital.builder()
				.id(hospital.getId())
				.name(hospital.getName())
				.lat(hospital.getLat())
				.lon(hospital.getLon())
				.availableBeds(hospital.getAvailableBeds())
				.specialities(hospital.getSpecialties())
				.build(),

			dtoHospital -> Hospital.builder()
				.name(dtoHospital.getName())
				.lat(dtoHospital.getLat())
				.lon(dtoHospital.getLon())
				.availableBeds(dtoHospital.getAvailableBeds())
				.specialties(dtoHospital.getSpecialities())
				.build());
	}
}
