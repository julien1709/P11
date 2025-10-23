package com.ci.medhead.service;

import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.SpecialtyGroup;
import com.ci.medhead.repository.RepositoryHospital;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ServiceHospitalTest {

    private RepositoryHospital repositoryHospital;
    private ServiceHospital serviceHospital;

    @BeforeEach
    void setUp() {
        repositoryHospital = mock(RepositoryHospital.class);
        serviceHospital = new ServiceHospital(repositoryHospital);
    }

    @Test
    void getAllAvailableSpecialties_shouldReturnEmptyList_whenNoHospitals() {
        // given
        when(repositoryHospital.findAll()).thenReturn(List.of());

        // when
        List<String> result = serviceHospital.getAllAvailableSpecialties();

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void getAllAvailableSpecialties_shouldReturnOnlySpecialtiesFromAvailableGroups() {
        // given
        Hospital h1 = Hospital.builder()
            .name("Hôpital A")
            .lat(48.85)
            .lon(2.35)
            .specialtyGroups(Set.of(SpecialtyGroup.GROUPE_CHIRURGICAL))
            .availableBeds(100)
            .build();

        Hospital h2 = Hospital.builder()
            .name("Hôpital B")
            .lat(48.86)
            .lon(2.36)
            .specialtyGroups(Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE))
            .availableBeds(50)
            .build();

        when(repositoryHospital.findAll()).thenReturn(List.of(h1, h2));

        // when
        List<String> result = serviceHospital.getAllAvailableSpecialties();

        // then
        assertThat(result).isNotEmpty();
        assertThat(result).contains("Chirurgie générale", "Cardiologie");
    }

    @Test
    void getAllAvailableSpecialties_shouldExcludeHospitalsWithNoBeds() {
        // given
        Hospital h1 = Hospital.builder()
            .name("Hôpital A")
            .lat(48.85)
            .lon(2.35)
            .specialtyGroups(Set.of(SpecialtyGroup.GROUPE_CHIRURGICAL))
            .availableBeds(0) // Pas de lits disponibles
            .build();

        Hospital h2 = Hospital.builder()
            .name("Hôpital B")
            .lat(48.86)
            .lon(2.36)
            .specialtyGroups(Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE))
            .availableBeds(50)
            .build();

        when(repositoryHospital.findAll()).thenReturn(List.of(h1, h2));

        // when
        List<String> result = serviceHospital.getAllAvailableSpecialties();

        // then
        assertThat(result).isNotEmpty();
        // Ne doit contenir que les spécialités du groupe médecine générale
        assertThat(result).contains("Cardiologie");
        assertThat(result).doesNotContain("Chirurgie générale");
    }

    @Test
    void getAllAvailableSpecialties_shouldNotDuplicateSpecialties_whenMultipleHospitalsHaveSameGroup() {
        // given
        Hospital h1 = Hospital.builder()
            .name("Hôpital A")
            .lat(48.85)
            .lon(2.35)
            .specialtyGroups(Set.of(SpecialtyGroup.GROUPE_CHIRURGICAL))
            .availableBeds(100)
            .build();

        Hospital h2 = Hospital.builder()
            .name("Hôpital B")
            .lat(48.86)
            .lon(2.36)
            .specialtyGroups(Set.of(SpecialtyGroup.GROUPE_CHIRURGICAL))
            .availableBeds(50)
            .build();

        when(repositoryHospital.findAll()).thenReturn(List.of(h1, h2));

        // when
        List<String> result = serviceHospital.getAllAvailableSpecialties();

        // then
        assertThat(result).isNotEmpty();
        // Vérifier qu'il n'y a pas de doublons
        long chirurgieGeneraleCount = result.stream()
            .filter(s -> s.equals("Chirurgie générale"))
            .count();
        assertThat(chirurgieGeneraleCount).isEqualTo(1);
    }

    @Test
    void getAllAvailableSpecialties_shouldReturnAllSpecialtiesFromMultipleGroups() {
        // given
        Hospital h1 = Hospital.builder()
            .name("Centre Hospitalier")
            .lat(48.85)
            .lon(2.35)
            .specialtyGroups(Set.of(
                SpecialtyGroup.GROUPE_CHIRURGICAL,
                SpecialtyGroup.GROUPE_MEDECINE_GENERALE,
                SpecialtyGroup.GROUPE_PEDIATRIQUE
            ))
            .availableBeds(200)
            .build();

        when(repositoryHospital.findAll()).thenReturn(List.of(h1));

        // when
        List<String> result = serviceHospital.getAllAvailableSpecialties();

        // then
        assertThat(result).isNotEmpty();
        assertThat(result).contains(
            "Chirurgie générale",
            "Cardiologie",
            "Pédiatrie"
        );
    }

    @Test
    void getAllAvailableSpecialties_shouldReturnSortedList() {
        // given
        Hospital h1 = Hospital.builder()
            .name("Hôpital A")
            .lat(48.85)
            .lon(2.35)
            .specialtyGroups(Set.of(SpecialtyGroup.GROUPE_CHIRURGICAL))
            .availableBeds(100)
            .build();

        when(repositoryHospital.findAll()).thenReturn(List.of(h1));

        // when
        List<String> result = serviceHospital.getAllAvailableSpecialties();

        // then
        assertThat(result).isNotEmpty();
        // Vérifier que la liste est triée alphabétiquement (case insensitive)
        for (int i = 0; i < result.size() - 1; i++) {
            assertThat(result.get(i).toLowerCase())
                .isLessThanOrEqualTo(result.get(i + 1).toLowerCase());
        }
    }
}
