package com.ci.medhead.service;

import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.Specialty;
import com.ci.medhead.model.dto.EmergencyRequest;
import com.ci.medhead.model.dto.EmergencyResponse;
import com.ci.medhead.repository.RepositoryHospital;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ServiceEmergencyTest {

    private MockWebServer mockServer;
    private RepositoryHospital repositoryHospital;
    private ServiceEmergency service;
    private GoogleDistanceService googleDistanceService;
    private ServicePatient servicePatient;


    @BeforeEach
    void setUp() throws IOException {
        mockServer = new MockWebServer();
        mockServer.start();
        repositoryHospital = mock(RepositoryHospital.class);
        googleDistanceService = mock(GoogleDistanceService.class);
        servicePatient = mock(ServicePatient.class);
        service = new ServiceEmergency(repositoryHospital, googleDistanceService, servicePatient);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockServer.shutdown();
    }

    @Test
    void testInvalidPhoneThrowsException() {
        // given
        RepositoryHospital repositoryHospital = mock(RepositoryHospital.class);
        GoogleDistanceService googleDistanceService = mock(GoogleDistanceService.class);
        ServicePatient servicePatient = mock(ServicePatient.class);

        ServiceEmergency service = new ServiceEmergency(repositoryHospital, googleDistanceService, servicePatient);

        EmergencyRequest req = new EmergencyRequest(
            45.75, 4.85, Specialty.CARDIOLOGY,
            "Jean", "Dupont", "123" // numéro invalide
        );

        // then
        assertThatThrownBy(() -> service.routeAndReserve(req))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Invalid phone number");
    }

    @Test
    void testNoHospitalAvailable() {
        when(repositoryHospital.findAll()).thenReturn(List.of());

        EmergencyResponse resp = service.routeAndReserve(
                new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY, "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalId()).isNull();
    }

    @Test
    void testHospitalChosenByGoogleDistance() {
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84, Set.of(Specialty.CARDIOLOGY), 2);
        Hospital h2 = new Hospital(2L, "Hopital B", 45.70, 4.80, Set.of(Specialty.CARDIOLOGY), 2);
        when(repositoryHospital.findAll()).thenReturn(List.of(h1, h2));

        String body = """
        {
          "rows": [{
            "elements": [
              { "status": "OK", "distance": { "text": "5 km", "value": 5000 } },
              { "status": "OK", "distance": { "text": "3 km", "value": 3000 } }
            ]
          }]
        }
        """;
        mockServer.enqueue(new MockResponse().setBody(body).addHeader("Content-Type", "application/json"));

        EmergencyResponse resp = service.routeAndReserve(
                new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY, "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalName()).isEqualTo("Hopital A");
        assertThat(resp.getDistanceKm()).isGreaterThan(1.3);
        verify(servicePatient).create(any());
        verify(repositoryHospital).save(any(Hospital.class));
    }

    @Test
    void testFallbackWhenGoogleEmpty() {
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84, Set.of(Specialty.CARDIOLOGY), 2);
        when(repositoryHospital.findAll()).thenReturn(List.of(h1));

        // Google renvoie un JSON vide
        mockServer.enqueue(new MockResponse()
                .setBody("{\"rows\":[]}")
                .addHeader("Content-Type", "application/json"));

        EmergencyResponse resp = service.routeAndReserve(
                new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY, "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalName()).isEqualTo("Hopital A");
        assertThat(resp.getDistanceKm()).isGreaterThan(0.1); // fallback haversine
        assertThat(resp.isReserved()).isTrue(); // fallback haversine
    }

    @Test
    void testHospitalReservedThenUnavailable() {
        // Hopital avec 1 seul lit dispo
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84, Set.of(Specialty.CARDIOLOGY), 1);
        when(repositoryHospital.findAll()).thenReturn(List.of(h1));

        String body = """
        {
          "rows": [{
            "elements": [ { "status": "OK", "distance": { "text": "2 km", "value": 2000 } } ]
          }]
        }
        """;
        mockServer.enqueue(new MockResponse().setBody(body).addHeader("Content-Type", "application/json"));

        // Premier appel : lit réservé avec succès
        EmergencyResponse resp1 = service.routeAndReserve(
                new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY, "Test", "Test", "0606060606"));
        assertThat(resp1.isReserved()).isTrue();
        verify(servicePatient).create(any());

        // Simuler qu'il n'y a plus de lit dispo
        when(repositoryHospital.findAll()).thenReturn(List.of(
                new Hospital(1L, "Hopital A", 45.76, 4.84, Set.of(Specialty.CARDIOLOGY), 0)
        ));

        mockServer.enqueue(new MockResponse().setBody(body).addHeader("Content-Type", "application/json"));
        EmergencyResponse resp2 = service.routeAndReserve(
                new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY, "Test", "Test", "0606060606"));
        verify(servicePatient, times(1)).create(any()); // pas de nouvel appel
        assertThat(resp2.isReserved()).isFalse();
    }

    @Test
    void testOnlyHospitalsWithMatchingSpecialty() {
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84, Set.of(Specialty.NEUROPATHOLOGY), 2);
        Hospital h2 = new Hospital(2L, "Hopital B", 45.70, 4.80, Set.of(Specialty.CARDIOLOGY), 2);
        when(repositoryHospital.findAll()).thenReturn(List.of(h1, h2));

        String body = """
        {
          "rows": [{
            "elements": [
              { "status": "OK", "distance": { "text": "5 km", "value": 5000 } }
            ]
          }]
        }
        """;
        mockServer.enqueue(new MockResponse().setBody(body).addHeader("Content-Type", "application/json"));

        EmergencyResponse resp = service.routeAndReserve(
                new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY, "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalName()).isEqualTo("Hopital B");
    }

    @Test
    void testGoogleReturnsZeroResults() {
        Hospital h1 = new Hospital(1L, "Hopital A", 45.76, 4.84, Set.of(Specialty.CARDIOLOGY), 2);
        when(repositoryHospital.findAll()).thenReturn(List.of(h1));

        String body = """
        {
          "rows": [{
            "elements": [
              { "status": "ZERO_RESULTS", "distance": null }
            ]
          }]
        }
        """;
        mockServer.enqueue(new MockResponse().setBody(body).addHeader("Content-Type", "application/json"));

        EmergencyResponse resp = service.routeAndReserve(
                new EmergencyRequest(45.75, 4.85, Specialty.CARDIOLOGY, "Test", "Test", "0606060606"));

        assertThat(resp.getHospitalName()).isEqualTo("Hopital A"); // fallback
    }
}
