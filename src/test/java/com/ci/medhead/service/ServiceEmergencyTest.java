package com.ci.medhead.service;

import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.Specialty;
import com.ci.medhead.model.dao.SpecialtyGroup;
import com.ci.medhead.model.dto.DistanceMatrixResponse;
import com.ci.medhead.model.dto.EmergencyRequest;
import com.ci.medhead.model.dto.EmergencyResponse;
import com.ci.medhead.repository.RepositoryHospital;
import org.junit.jupiter.api.*;
import java.util.List;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServiceEmergencyTest {

    private RepositoryHospital repositoryHospital;
    private GoogleDistanceService googleDistanceService;
    private ServicePatient servicePatient;
    private ServiceEmergency service;

    @BeforeEach
    void setUp() {
        repositoryHospital = mock(RepositoryHospital.class);
        googleDistanceService = mock(GoogleDistanceService.class);
        servicePatient = mock(ServicePatient.class);
        service = new ServiceEmergency(repositoryHospital, googleDistanceService, servicePatient);
    }

    @Test
    void testInvalidPhoneThrowsException() {
        EmergencyRequest req = new EmergencyRequest(
            45.75, 4.85, Specialty.CARDIOLOGY.getDisplayName(),
            "Jean", "Dupont", "123" // numéro invalide
        );

        assertThatThrownBy(() -> service.routeAndReserve(req))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Invalid phone number");
    }

    @Test
    void testNoHospitalAvailable() {
        when(repositoryHospital.findNearestHospitals(anyDouble(), anyDouble(), anyString()))
            .thenReturn(List.of());

        EmergencyResponse resp = service.routeAndReserve(
            new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY.getDisplayName(),
                "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalId()).isNull();
        assertThat(resp.isReserved()).isFalse();
    }

    @Test
    void testHospitalChosenByGoogleDistance() {
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84,
            Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE), 2);
        Hospital h2 = new Hospital(2L, "Hopital B", 45.70, 4.80,
            Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE), 2);
        when(repositoryHospital.findNearestHospitals(anyDouble(), anyDouble(), anyString()))
            .thenReturn(List.of(h1, h2));

        DistanceMatrixResponse.Element e1 = new DistanceMatrixResponse.Element(
            new DistanceMatrixResponse.Distance("5 km", 5000), "OK");
        DistanceMatrixResponse.Element e2 = new DistanceMatrixResponse.Element(
            new DistanceMatrixResponse.Distance("3 km", 3000), "OK");
        DistanceMatrixResponse.Row row = new DistanceMatrixResponse.Row(List.of(e1, e2));
        DistanceMatrixResponse response = new DistanceMatrixResponse(List.of(row));

        when(googleDistanceService.fetchGoogleDistances(anyString(), anyString()))
            .thenReturn(response);
        when(repositoryHospital.decrementAvailableBedIfPossible(2L)).thenReturn(1);

        EmergencyResponse resp = service.routeAndReserve(
            new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY.getDisplayName(),
                "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalName()).isEqualTo("Hopital B");
        assertThat(resp.getDistanceKm()).isEqualTo(3.0);
        assertThat(resp.isReserved()).isTrue();
        verify(servicePatient).findByNameOrCreate(any(), any(), any());
    }

    @Test
    void testFallbackWhenGoogleFails() {
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84,
            Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE), 2);
        when(repositoryHospital.findNearestHospitals(anyDouble(), anyDouble(), anyString()))
            .thenReturn(List.of(h1));

        when(googleDistanceService.fetchGoogleDistances(anyString(), anyString()))
            .thenThrow(new RuntimeException("API error"));
        when(repositoryHospital.decrementAvailableBedIfPossible(1L)).thenReturn(1);

        EmergencyResponse resp = service.routeAndReserve(
            new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY.getDisplayName(),
                "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalName()).isEqualTo("Hopital A");
        assertThat(resp.getDistanceKm()).isGreaterThan(0);
        assertThat(resp.isReserved()).isTrue();
    }

    @Test
    void testReservationFailsWhenNoBedsAvailable() {
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84,
            Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE), 0);
        when(repositoryHospital.findNearestHospitals(anyDouble(), anyDouble(), anyString()))
            .thenReturn(List.of(h1));
        when(repositoryHospital.decrementAvailableBedIfPossible(1L)).thenReturn(0);

        EmergencyResponse resp = service.routeAndReserve(
            new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY.getDisplayName(),
                "Test", "Test", "0606060606"));

        assertThat(resp.isReserved()).isFalse();
        verify(servicePatient, never()).findByNameOrCreate(any(), any(), any());
    }

    @Test
    void testGoogleReturnsZeroResultsThenFallback() {
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84,
            Set.of(SpecialtyGroup.GROUPE_MEDECINE_GENERALE), 2);
        when(repositoryHospital.findNearestHospitals(anyDouble(), anyDouble(), anyString()))
            .thenReturn(List.of(h1));

        DistanceMatrixResponse.Element e1 = new DistanceMatrixResponse.Element(
            new DistanceMatrixResponse.Distance("ZERO_RESULTS", 0), "OK");
        DistanceMatrixResponse.Row row = new DistanceMatrixResponse.Row(List.of(e1));
        DistanceMatrixResponse response = new DistanceMatrixResponse(List.of(row));

        when(googleDistanceService.fetchGoogleDistances(anyString(), anyString()))
            .thenReturn(response);
        when(repositoryHospital.decrementAvailableBedIfPossible(1L)).thenReturn(1);

        EmergencyResponse resp = service.routeAndReserve(
            new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY.getDisplayName(),
                "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalName()).isEqualTo("Hopital A");
        assertThat(resp.isReserved()).isTrue();
    }
}
