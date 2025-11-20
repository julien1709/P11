package com.ci.medhead.service;

import java.util.List;
import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dto.DTOHospital;
import com.ci.medhead.repository.RepositoryHospital;
import com.ci.medhead.repository.RepositorySpecialty;
import org.springframework.stereotype.Service;

@Service
public class ServiceHospital extends GenericServiceImpl<DTOHospital, Hospital, Long> {

	private final RepositorySpecialty repositorySpecialty;

	public ServiceHospital(RepositoryHospital repositoryHospital, RepositorySpecialty repositorySpecialty) {
		super(repositoryHospital,
			hospital -> DTOHospital.builder()
				.id(hospital.getId())
				.name(hospital.getName())
				.lat(hospital.getLat())
				.lon(hospital.getLon())
				.availableBeds(hospital.getAvailableBeds())
				.specialtyGroups(hospital.getSpecialtyGroups())
				.build(),

			dtoHospital -> Hospital.builder()
				.name(dtoHospital.getName())
				.lat(dtoHospital.getLat())
				.lon(dtoHospital.getLon())
				.availableBeds(dtoHospital.getAvailableBeds())
				.specialtyGroups(dtoHospital.getSpecialtyGroups())
				.build());
		this.repositorySpecialty = repositorySpecialty;
	}

	/**
	 * Récupère toutes les spécialités disponibles parmi les hôpitaux
	 */
	public List<String> getAllAvailableSpecialties() {
		return repositorySpecialty.findAvailableSpecialties();
	}
}
