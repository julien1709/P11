package com.ci.medhead.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.SpecialtyGroup;
import com.ci.medhead.model.dto.DTOHospital;
import com.ci.medhead.repository.RepositoryHospital;
import com.ci.medhead.repository.RepositorySpecialty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceHospitalTest {

	private RepositoryHospital repositoryHospital;
	private RepositorySpecialty repositorySpecialty;
	private ServiceHospital service;

	@BeforeEach
	void setUp() {
		repositoryHospital = mock(RepositoryHospital.class);
		repositorySpecialty = mock(RepositorySpecialty.class);
		service = new ServiceHospital(repositoryHospital, repositorySpecialty);
	}

	@Test
	void getAllAvailableSpecialties_returnsListFromRepository() {
		// GIVEN
		List<String> mockSpecialties = List.of("Cardiologie", "Chirurgie", "Pédiatrie");
		when(repositorySpecialty.findAvailableSpecialties()).thenReturn(mockSpecialties);

		// WHEN
		List<String> result = service.getAllAvailableSpecialties();

		// THEN
		assertThat(result).containsExactlyInAnyOrder("Cardiologie", "Chirurgie", "Pédiatrie");
		verify(repositorySpecialty, times(1)).findAvailableSpecialties();
		verifyNoInteractions(repositoryHospital);
	}

	@Test
	void mappingEntityToDTO_shouldMapAllFieldsCorrectly() {
		// GIVEN
		SpecialtyGroup chirurgie = SpecialtyGroup.builder().name("CHIRURGICAL").build();
		Hospital hospital = Hospital.builder()
			.id(1L)
			.name("Hôpital Général")
			.lat(45.75)
			.lon(4.85)
			.availableBeds(100)
			.specialtyGroups(Set.of(chirurgie))
			.build();

		// WHEN
		DTOHospital dto = service.entityToDtoMapper.apply(hospital);

		// THEN
		assertThat(dto.getId()).isEqualTo(1L);
		assertThat(dto.getName()).isEqualTo("Hôpital Général");
		assertThat(dto.getLat()).isEqualTo(45.75);
		assertThat(dto.getLon()).isEqualTo(4.85);
		assertThat(dto.getAvailableBeds()).isEqualTo(100);
		assertThat(dto.getSpecialtyGroups()).containsExactly(chirurgie);
	}

	@Test
	void mappingDTOToEntity_shouldMapAllFieldsCorrectly() {
		// GIVEN
		SpecialtyGroup chirurgie = SpecialtyGroup.builder().name("CHIRURGICAL").build();
		DTOHospital dto = DTOHospital.builder()
			.id(1L)
			.name("Hôpital Général")
			.lat(45.75)
			.lon(4.85)
			.availableBeds(100)
			.specialtyGroups(Set.of(chirurgie))
			.build();

		// WHEN
		Hospital entity = service.dtoToEntityMapper.apply(dto);

		// THEN
		assertThat(entity.getName()).isEqualTo("Hôpital Général");
		assertThat(entity.getLat()).isEqualTo(45.75);
		assertThat(entity.getLon()).isEqualTo(4.85);
		assertThat(entity.getAvailableBeds()).isEqualTo(100);
		assertThat(entity.getSpecialtyGroups()).containsExactly(chirurgie);
	}
}

