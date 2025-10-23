package com.ci.medhead.service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.Specialty;
import com.ci.medhead.model.dao.SpecialtyGroup;
import com.ci.medhead.model.dto.DTOHospital;
import com.ci.medhead.repository.RepositoryHospital;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class ServiceHospital extends GenericServiceImpl<DTOHospital, Hospital, Long> {

	@PostConstruct
	public void seed() {
		if (repository.count() == 0) {
			// Hôpitaux avec différents groupes de spécialités
			repository.save(Hospital.builder()
				.name("Hôpital Fred Brooks")
				.lat(48.8566)
				.lon(2.3522) // Paris
				.specialtyGroups(Set.of(SpecialtyGroup.GROUPE_PATHOLOGIE, SpecialtyGroup.GROUPE_PSYCHIATRIE))
				.availableBeds(200)
				.build());

			repository.save(Hospital.builder()
				.name("Hôpital Julia Crusher")
				.lat(48.85)
				.lon(2.35) // Paris 15e
				.specialtyGroups(Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, SpecialtyGroup.GROUPE_CHIRURGICAL))
				.availableBeds(150)
				.build());

			repository.save(Hospital.builder()
				.name("Hôpital Beverly Bashir")
				.lat(48.90)
				.lon(2.40) // Paris 19e
				.specialtyGroups(Set.of(SpecialtyGroup.GROUPE_PATHOLOGIE, SpecialtyGroup.GROUPE_RADIOLOGIE))
				.availableBeds(400)
				.build());

			repository.save(Hospital.builder()
				.name("Centre Hospitalier Universitaire de Paris")
				.lat(48.8406)
				.lon(2.3533) // Paris 13e
				.specialtyGroups(Set.of(
					SpecialtyGroup.GROUPE_CHIRURGICAL,
					SpecialtyGroup.GROUPE_MEDECINE_GENERALE,
					SpecialtyGroup.MEDECINE_URGENCE,
					SpecialtyGroup.GROUPE_PEDIATRIQUE
				))
				.availableBeds(800)
				.build());

			repository.save(Hospital.builder()
				.name("Hôpital des Enfants Malades")
				.lat(48.8467)
				.lon(2.3389) // Paris 6e
				.specialtyGroups(Set.of(SpecialtyGroup.GROUPE_PEDIATRIQUE, SpecialtyGroup.GROUPE_CHIRURGICAL))
				.availableBeds(120)
				.build());

			repository.save(Hospital.builder()
				.name("Institut de Cardiologie")
				.lat(48.8738)
				.lon(2.3364) // Paris 18e
				.specialtyGroups(Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, SpecialtyGroup.GROUPE_CHIRURGICAL))
				.availableBeds(180)
				.build());

			repository.save(Hospital.builder()
				.name("Centre Psychiatrique Sainte-Anne")
				.lat(48.8311)
				.lon(2.3397) // Paris 14e
				.specialtyGroups(Set.of(SpecialtyGroup.GROUPE_PSYCHIATRIE))
				.availableBeds(300)
				.build());

			repository.save(Hospital.builder()
				.name("Hôpital Dentaire")
				.lat(48.8589)
				.lon(2.3469) // Paris 4e
				.specialtyGroups(Set.of(SpecialtyGroup.GROUPE_DENTAIRE))
				.availableBeds(50)
				.build());

			repository.save(Hospital.builder()
				.name("Centre d'Oncologie")
				.lat(48.8412)
				.lon(2.3250) // Paris 14e
				.specialtyGroups(Set.of(SpecialtyGroup.ONCOLOGIE_CLINIQUE, SpecialtyGroup.GROUPE_RADIOLOGIE))
				.availableBeds(220)
				.build());

			repository.save(Hospital.builder()
				.name("Maternité Port-Royal")
				.lat(48.8387)
				.lon(2.3410) // Paris 5e
				.specialtyGroups(Set.of(SpecialtyGroup.OBSTETRIQUE_ET_GYNECOLOGIE, SpecialtyGroup.GROUPE_PEDIATRIQUE))
				.availableBeds(100)
				.build());

			repository.save(Hospital.builder()
				.name("Centre de Santé Publique")
				.lat(48.8660)
				.lon(2.3260) // Paris 8e
				.specialtyGroups(Set.of(SpecialtyGroup.GROUPE_PRONOSTICS_ET_SANTE_COMMUNAUTAIRE))
				.availableBeds(80)
				.build());

			repository.save(Hospital.builder()
				.name("Hôpital d'Urgence et Traumatologie")
				.lat(48.8920)
				.lon(2.3580) // Paris 19e
				.specialtyGroups(Set.of(
					SpecialtyGroup.MEDECINE_URGENCE,
					SpecialtyGroup.GROUPE_CHIRURGICAL,
					SpecialtyGroup.ANESTHESIE
				))
				.availableBeds(350)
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
				.specialtyGroups(hospital.getSpecialtyGroups())
				.build(),

			dtoHospital -> Hospital.builder()
				.name(dtoHospital.getName())
				.lat(dtoHospital.getLat())
				.lon(dtoHospital.getLon())
				.availableBeds(dtoHospital.getAvailableBeds())
				.specialtyGroups(dtoHospital.getSpecialtyGroups())
				.build());
	}

	/**
	 * Récupère toutes les spécialités disponibles parmi les hôpitaux
	 */
	public List<String> getAllAvailableSpecialties() {
		Set<SpecialtyGroup> availableGroups = repository.findAll().stream()
			.filter(hospital ->  hospital.getAvailableBeds() > 0)
			.flatMap(hospital -> hospital.getSpecialtyGroups().stream())
			.collect(Collectors.toSet());

		return Arrays.stream(Specialty.values())
			.filter(specialty -> availableGroups.contains(specialty.getGroup()))
			.map(Specialty::getDisplayName)
			.sorted(Comparator.comparing(String::toLowerCase))
			.toList();
	}
}
