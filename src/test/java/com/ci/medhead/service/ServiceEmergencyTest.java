package com.ci.medhead.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyDouble;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.SpecialtyGroup;
import com.ci.medhead.model.dto.DistanceMatrixResponse;
import com.ci.medhead.model.dto.EmergencyRequest;
import com.ci.medhead.model.dto.EmergencyResponse;
import com.ci.medhead.repository.RepositoryHospital;
import com.ci.medhead.repository.RepositorySpecialty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceEmergencyTest {

	private RepositoryHospital repositoryHospital;
	private RepositorySpecialty repositorySpecialty;
	private GoogleDistanceService googleDistanceService;
	private ServicePatient servicePatient;
	private ServiceEmergency service;

	@BeforeEach
	void setUp() {
		repositoryHospital = mock(RepositoryHospital.class);
		repositorySpecialty = mock(RepositorySpecialty.class);
		googleDistanceService = mock(GoogleDistanceService.class);
		servicePatient = mock(ServicePatient.class);
		service = new ServiceEmergency(repositoryHospital, googleDistanceService, servicePatient, repositorySpecialty);
	}

	@Test
	void testInvalidPhoneThrowsException() {
		EmergencyRequest req = new EmergencyRequest(
			45.75, 4.85, "CARDIOLOGIE",
			"Jean", "Dupont", "123"
		);

		assertThatThrownBy(() -> service.routeAndReserve(req))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Invalid phone number");
	}

	@Test
	void testNoHospitalAvailable() {
		when(repositoryHospital.findNearestHospitalsBySpecialty(anyDouble(), anyDouble(), anyString()))
			.thenReturn(List.of());

		EmergencyResponse resp = service.routeAndReserve(
			new EmergencyRequest(45.75, 4.85, "CARDIOLOGIE",
				"Test", "Test", "0606060606"));

		assertThat(resp.getHospitalId()).isNull();
		assertThat(resp.isReserved()).isFalse();
	}

	@Test
	void testHospitalChosenByGoogleDistance() {
		Hospital h1 = Hospital.builder()
			.id(1L)
			.name("Hopital A")
			.lat(45.76)
			.lon(4.84)
			.specialtyGroups(Set.of(SpecialtyGroup.builder().name("MEDECINE_GENERALE").build()))
			.availableBeds(2)
			.build();

		Hospital h2 = Hospital.builder()
			.id(2L)
			.name("Hopital B")
			.lat(46.70) // 🧠 éloigné exprès pour simuler >5 km
			.lon(4.80)
			.specialtyGroups(Set.of(SpecialtyGroup.builder().name("MEDECINE_GENERALE").build()))
			.availableBeds(2)
			.build();

		when(repositoryHospital.findNearestHospitalsBySpecialty(anyDouble(), anyDouble(), anyString()))
			.thenReturn(List.of(h1, h2));

		DistanceMatrixResponse.Element e1 = new DistanceMatrixResponse.Element(
			new DistanceMatrixResponse.Distance("5 km", 5000), "OK");
		DistanceMatrixResponse.Element e2 = new DistanceMatrixResponse.Element(
			new DistanceMatrixResponse.Distance("3 km", 3000), "OK");
		DistanceMatrixResponse.Row row = new DistanceMatrixResponse.Row(List.of(e1, e2));
		DistanceMatrixResponse response = new DistanceMatrixResponse(List.of(row));

		when(googleDistanceService.fetchGoogleDistances(anyString(), anyString()))
			.thenReturn(response);
		when(repositoryHospital.decrementAvailableBedIfPossible(1L)).thenReturn(1);

		EmergencyResponse resp = service.routeAndReserve(
			new EmergencyRequest(45.75, 4.85, "Médecine Interne",
				"Test", "Test", "0606060606"));

		assertThat(resp.getHospitalName()).isEqualTo("Hopital A");
		assertThat(resp.getDistanceKm()).isEqualTo(1.3558617071415648);
		assertThat(resp.isReserved()).isTrue();
		verify(servicePatient).findByNameOrCreate(any(), any(), any());
	}


	@Test
	void testFallbackWhenGoogleFails() {
		Hospital h1 = Hospital.builder()
			.id(1L)
			.name("Hopital A")
			.lat(45.76)
			.lon(4.84)
			.specialtyGroups(Set.of(SpecialtyGroup.builder().name("MEDECINE_GENERALE").build()))
			.availableBeds(2)
			.build();

		when(repositoryHospital.findNearestHospitalsBySpecialty(anyDouble(), anyDouble(), anyString()))
			.thenReturn(List.of(h1));

		when(googleDistanceService.fetchGoogleDistances(anyString(), anyString()))
			.thenThrow(new RuntimeException("API error"));
		when(repositoryHospital.decrementAvailableBedIfPossible(1L)).thenReturn(1);

		EmergencyResponse resp = service.routeAndReserve(
			new EmergencyRequest(45.75, 4.85, "CARDIOLOGIE",
				"Test", "Test", "0606060606"));

		assertThat(resp.getHospitalName()).isEqualTo("Hopital A");
		assertThat(resp.getDistanceKm()).isGreaterThan(0);
		assertThat(resp.isReserved()).isTrue();
	}

	@Test
	void testReservationFailsWhenNoBedsAvailable() {
		Hospital h1 = Hospital.builder()
			.id(1L)
			.name("Hopital A")
			.lat(45.76)
			.lon(4.84)
			.specialtyGroups(Set.of(SpecialtyGroup.builder().name("MEDECINE_GENERALE").build()))
			.availableBeds(0)
			.build();

		when(repositoryHospital.findNearestHospitalsBySpecialty(anyDouble(), anyDouble(), anyString()))
			.thenReturn(List.of(h1));
		when(repositoryHospital.decrementAvailableBedIfPossible(1L)).thenReturn(0);

		EmergencyResponse resp = service.routeAndReserve(
			new EmergencyRequest(45.75, 4.85, "CARDIOLOGIE",
				"Test", "Test", "0606060606"));

		assertThat(resp.isReserved()).isFalse();
		verify(servicePatient, never()).findByNameOrCreate(any(), any(), any());
	}

	@Test
	void testGoogleReturnsZeroResultsThenFallback() {
		Hospital h1 = Hospital.builder()
			.id(1L)
			.name("Hopital A")
			.lat(45.76)
			.lon(4.84)
			.specialtyGroups(Set.of(SpecialtyGroup.builder().name("MEDECINE_GENERALE").build()))
			.availableBeds(2)
			.build();

		when(repositoryHospital.findNearestHospitalsBySpecialty(anyDouble(), anyDouble(), anyString()))
			.thenReturn(List.of(h1));

		DistanceMatrixResponse.Element e1 = new DistanceMatrixResponse.Element(
			new DistanceMatrixResponse.Distance("ZERO_RESULTS", 0), "OK");
		DistanceMatrixResponse.Row row = new DistanceMatrixResponse.Row(List.of(e1));
		DistanceMatrixResponse response = new DistanceMatrixResponse(List.of(row));

		when(googleDistanceService.fetchGoogleDistances(anyString(), anyString()))
			.thenReturn(response);
		when(repositoryHospital.decrementAvailableBedIfPossible(1L)).thenReturn(1);

		EmergencyResponse resp = service.routeAndReserve(
			new EmergencyRequest(45.75, 4.85, "CARDIOLOGIE",
				"Test", "Test", "0606060606"));

		assertThat(resp.getHospitalName()).isEqualTo("Hopital A");
		assertThat(resp.isReserved()).isTrue();
	}
}

