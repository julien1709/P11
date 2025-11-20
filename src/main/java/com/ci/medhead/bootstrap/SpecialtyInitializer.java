package com.ci.medhead.bootstrap;

import static java.util.Map.entry;

import java.util.Map;
import com.ci.medhead.model.dao.Specialty;
import com.ci.medhead.model.dao.SpecialtyGroup;
import com.ci.medhead.repository.RepositorySpecialty;
import com.ci.medhead.repository.RepositorySpecialtyGroup;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
@RequiredArgsConstructor
public class SpecialtyInitializer implements CommandLineRunner {

	private final RepositorySpecialtyGroup groupRepo;
	private final RepositorySpecialty repositorySpecialty;

	@Override
	@Transactional
	public void run(String... args) throws Exception {

		Map<String, String[]> referenceData = Map.ofEntries(
			entry("PATHOLOGIE", new String[] { "Cardiologie", "Chirurgie Cardiaque", "Pathologie Générale" }),
			entry("CHIRURGICAL", new String[] { "Chirurgie Générale", "Chirurgie Orthopédique", "Neurochirurgie" }),
			entry("URGENCE", new String[] { "Médecine d'Urgence", "Traumatologie" }),
			entry("PEDIATRIQUE", new String[] { "Pédiatrie Générale", "Néonatalogie" }),
			entry("ONCOLOGIE_CLINIQUE", new String[] { "Oncologie Médicale", "Radiothérapie" }),
			entry("NEUROLOGIE", new String[] { "Neurologie", "Neurosciences" }),
			entry("DERMATOLOGIE", new String[] { "Dermatologie" }),
			entry("OBSTETRIQUE_ET_GYNECOLOGIE", new String[] { "Obstétrique", "Gynécologie" }),
			entry("PSYCHIATRIE", new String[] { "Psychiatrie", "Psychologie Clinique" }),
			entry("MEDECINE_GENERALE", new String[] { "Médecine Interne", "Médecine Générale" }),
			entry("PRONOSTICS_ET_SANTE_COMMUNAUTAIRE", new String[] { "Santé Publique", "Prévention Médicale" }),
			entry("DENTAIRE", new String[] { "Dentisterie", "Chirurgie Dentaire" }),
			entry("ANESTHESIE", new String[] { "Anesthésie", "Réanimation" }),
			entry("RADIOLOGIE", new String[] { "Radiologie Médicale", "Imagerie Médicale", "IRM et Scanner"  })
		);

		for(Map.Entry<String, String[]> entry : referenceData.entrySet()) {
			SpecialtyGroup group = groupRepo.findByName(entry.getKey())
				.orElseGet(() -> groupRepo.save(new SpecialtyGroup(entry.getKey())));

			for(String specialtyName : entry.getValue()) {
				if(repositorySpecialty.findSpecialtyByDisplayName(specialtyName).isEmpty()) {
					repositorySpecialty.save(new Specialty(specialtyName, group));
				}
			}
		}

		System.out.println("✅ Reference data initialized successfully.");
	}
}
