package com.ci.medhead.service;

import java.time.LocalDateTime;
import com.ci.medhead.model.dao.Patient;
import com.ci.medhead.model.dto.DTOPatient;
import com.ci.medhead.model.dto.DTORequest;
import com.ci.medhead.repository.RepositoryPatient;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class ServicePatient extends GenericServiceImpl<DTOPatient, Patient, Long> {

	public ServicePatient(RepositoryPatient repositoryPatient) {
		super(repositoryPatient,
			patient -> DTOPatient.builder()
				.id(patient.getId())
				.firstName(patient.getFirstName())
				.lastName(patient.getLastName())
				.phoneNumber(patient.getPhoneNumber())
				.build(),

			dtoPatient -> Patient.builder()
				.firstName(dtoPatient.getFirstName())
				.lastName(dtoPatient.getLastName())
				.phoneNumber(dtoPatient.getPhoneNumber())
				.arrivalDate(LocalDateTime.now())
				.build());
	}

	@Transactional
	public DTOPatient findByNameOrCreate(String firstName, String lastName, String phoneNumber) {
		return ((RepositoryPatient) repository).findByFirstNameAndLastNameAndPhoneNumber(firstName, lastName, phoneNumber)
			.map(entityToDtoMapper)
			.orElseGet(() -> {
				try {
					DTOPatient dtoPatient = DTOPatient.builder()
						.firstName(firstName)
						.lastName(lastName)
						.phoneNumber(phoneNumber)
						.arrivalDate(LocalDateTime.now())
						.build();
					return create(new DTORequest<>(dtoPatient));
				} catch (DataIntegrityViolationException e) {
					// Un autre thread a inséré le patient entre-temps
					return ((RepositoryPatient) repository)
						.findByFirstNameAndLastNameAndPhoneNumber(firstName, lastName, phoneNumber)
						.map(entityToDtoMapper)
						.orElseThrow();
				}
			});
	}

}
