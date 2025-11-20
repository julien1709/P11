package com.ci.medhead.bootstrap;

import java.util.Set;
import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.SpecialtyGroup;
import com.ci.medhead.repository.RepositoryHospital;
import com.ci.medhead.repository.RepositorySpecialtyGroup;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
@RequiredArgsConstructor
public class HospitalSeeder implements CommandLineRunner {

	private final RepositoryHospital repository;
	private final RepositorySpecialtyGroup groupRepository;

	private SpecialtyGroup findGroup(String name) {
		return groupRepository.findByName(name)
			.orElseThrow(
				() -> new IllegalStateException("❌ Le groupe " + name + " n'existe pas en base."));
	}

	@Override
	@Transactional
	public void run(String... args) throws Exception {
		if(repository.count() > 0) {
			System.out.println("✅ Hôpitaux déjà initialisés.");
			return;
		}

		SpecialtyGroup pathologie = findGroup("PATHOLOGIE");
		SpecialtyGroup psychiatrie = findGroup("PSYCHIATRIE");
		SpecialtyGroup medecineGenerale = findGroup("MEDECINE_GENERALE");
		SpecialtyGroup chirurgical = findGroup("CHIRURGICAL");
		SpecialtyGroup radiologie = findGroup("RADIOLOGIE");
		SpecialtyGroup pediatrique = findGroup("PEDIATRIQUE");
		SpecialtyGroup urgence = findGroup("URGENCE");
		SpecialtyGroup dentaire = findGroup("DENTAIRE");
		SpecialtyGroup oncologie = findGroup("ONCOLOGIE_CLINIQUE");
		SpecialtyGroup gynecologie = findGroup("OBSTETRIQUE_ET_GYNECOLOGIE");
		SpecialtyGroup santePublique = findGroup("PRONOSTICS_ET_SANTE_COMMUNAUTAIRE");
		SpecialtyGroup anesthesie = findGroup("ANESTHESIE");

		repository.save(Hospital.builder()
			.name("Hôpital Fred Brooks")
			.lat(48.8566)
			.lon(2.3522)
			.specialtyGroups(Set.of(pathologie, psychiatrie))
			.availableBeds(200)
			.build());

		repository.save(Hospital.builder()
			.name("Hôpital Julia Crusher")
			.lat(48.85)
			.lon(2.35)
			.specialtyGroups(Set.of(medecineGenerale, chirurgical))
			.availableBeds(150)
			.build());

		repository.save(Hospital.builder()
			.name("Hôpital Beverly Bashir")
			.lat(48.90)
			.lon(2.40)
			.specialtyGroups(Set.of(pathologie, radiologie))
			.availableBeds(400)
			.build());

		repository.save(Hospital.builder()
			.name("Centre Hospitalier Universitaire de Paris")
			.lat(48.8406)
			.lon(2.3533)
			.specialtyGroups(Set.of(chirurgical, medecineGenerale, urgence, pediatrique))
			.availableBeds(800)
			.build());

		repository.save(Hospital.builder()
			.name("Hôpital des Enfants Malades")
			.lat(48.8467)
			.lon(2.3389)
			.specialtyGroups(Set.of(pediatrique, chirurgical))
			.availableBeds(120)
			.build());

		repository.save(Hospital.builder()
			.name("Institut de Cardiologie")
			.lat(48.8738)
			.lon(2.3364)
			.specialtyGroups(Set.of(medecineGenerale, chirurgical))
			.availableBeds(180)
			.build());

		repository.save(Hospital.builder()
			.name("Centre Psychiatrique Sainte-Anne")
			.lat(48.8311)
			.lon(2.3397)
			.specialtyGroups(Set.of(psychiatrie))
			.availableBeds(300)
			.build());

		repository.save(Hospital.builder()
			.name("Hôpital Dentaire")
			.lat(48.8589)
			.lon(2.3469)
			.specialtyGroups(Set.of(dentaire))
			.availableBeds(50)
			.build());

		repository.save(Hospital.builder()
			.name("Centre d'Oncologie")
			.lat(48.8412)
			.lon(2.3250)
			.specialtyGroups(Set.of(oncologie, radiologie))
			.availableBeds(220)
			.build());

		repository.save(Hospital.builder()
			.name("Maternité Port-Royal")
			.lat(48.8387)
			.lon(2.3410)
			.specialtyGroups(Set.of(gynecologie, pediatrique))
			.availableBeds(100)
			.build());

		repository.save(Hospital.builder()
			.name("Centre de Santé Publique")
			.lat(48.8660)
			.lon(2.3260)
			.specialtyGroups(Set.of(santePublique))
			.availableBeds(80)
			.build());

		repository.save(Hospital.builder()
			.name("Hôpital d'Urgence et Traumatologie")
			.lat(48.8920)
			.lon(2.3580)
			.specialtyGroups(Set.of(urgence, chirurgical, anesthesie))
			.availableBeds(350)
			.build());

		System.out.println("✅ Hôpitaux insérés avec succès !");
	}
}
