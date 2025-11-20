package com.ci.medhead.service;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.Specialty;
import com.ci.medhead.model.dto.DistanceMatrixResponse;
import com.ci.medhead.model.dto.EmergencyRequest;
import com.ci.medhead.model.dto.EmergencyResponse;
import com.ci.medhead.repository.RepositoryHospital;
import com.ci.medhead.repository.RepositorySpecialty;
import jakarta.annotation.PostConstruct;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceEmergency {

	private static final ExecutorService VIRTUAL_EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

	private final RepositoryHospital repositoryHospital;
	private final GoogleDistanceService googleDistanceService;
	private final ServicePatient servicePatient;
	private final RepositorySpecialty repositorySpecialty;

	@Value("${google.api.key}")
	private String googleApiKey;

	public ServiceEmergency(RepositoryHospital repositoryHospital, GoogleDistanceService googleDistanceService,
		ServicePatient servicePatient, RepositorySpecialty repositorySpecialty) {
		this.repositoryHospital = repositoryHospital;
		this.googleDistanceService = googleDistanceService;
		this.servicePatient = servicePatient;
		this.repositorySpecialty = repositorySpecialty;
	}

	/**
	 * Formule de Haversine en km
	 */
	static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
		double R = 6371.0088;
		double dLat = Math.toRadians(lat2 - lat1);
		double dLon = Math.toRadians(lon2 - lon1);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
			+ Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
			* Math.sin(dLon / 2) * Math.sin(dLon / 2);
		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		return R * c;
	}

	@PostConstruct
	private void init() {
		if(StringUtils.isBlank(googleApiKey)) {
			throw new IllegalArgumentException("Google API Key is required");
		}
	}

	/**
	 * Choisit l’hôpital et réserve un lit
	 */
	@Transactional
	public EmergencyResponse routeAndReserve(EmergencyRequest req) {
		if (StringUtils.isEmpty(req.getPhoneNumber()) || !req.getPhoneNumber().matches("^\\d{10}$")) {
			throw new IllegalArgumentException("Invalid phone number");
		}

		long start = System.currentTimeMillis();
		List<Hospital> candidates = repositoryHospital.findNearestHospitalsBySpecialty(
			req.getLatitude(), req.getLongitude(), req.getSpecialty());
		System.out.println("SQL: " + (System.currentTimeMillis() - start) + "ms");

		if (candidates.isEmpty()) {
			return new EmergencyResponse(null, null, Double.NaN, false);
		}
		start = System.currentTimeMillis();

		RoadResult result = getNearestByRoad(req, candidates);
		System.out.println("Google: " + (System.currentTimeMillis() - start) + "ms");

		Hospital chosen = result.hospital();

		start = System.currentTimeMillis();
		int updated = repositoryHospital.decrementAvailableBedIfPossible(chosen.getId());
		System.out.println("UPDATE: " + (System.currentTimeMillis() - start) + "ms");

		boolean reserved = updated > 0;

		start = System.currentTimeMillis();

		if (reserved) {
			CompletableFuture.runAsync(() ->
					servicePatient.findByNameOrCreate(req.getFirstName(), req.getLastName(), req.getPhoneNumber()),
				VIRTUAL_EXECUTOR
			);
		}
		System.out.println("Patient async launch: " + (System.currentTimeMillis() - start) + "ms");

		return new EmergencyResponse(chosen.getId(), chosen.getName(), result.distanceKm(), reserved);
	}

	private RoadResult getNearestByRoad(EmergencyRequest req, List<Hospital> hospitals) {
		String origins = req.getLatitude() + "," + req.getLongitude();

		// 1️⃣ Tri rapide par Haversine
		Hospital nearestGeo = hospitals.stream()
			.min(Comparator.comparingDouble(h -> distanceKm(
				req.getLatitude(), req.getLongitude(), h.getLat(), h.getLon())))
			.orElse(null);

		if (nearestGeo == null) return new RoadResult(null, Double.NaN);

		double distKm = distanceKm(req.getLatitude(), req.getLongitude(), nearestGeo.getLat(), nearestGeo.getLon());

		// 2️⃣ Si déjà < 5 km -> inutile d’appeler Google
		if (distKm < 5.0) {
			return new RoadResult(nearestGeo, distKm);
		}

		// 3️⃣ Sinon, appel Google optimisé
		String destinations = hospitals.stream()
			.map(h -> h.getLat() + "," + h.getLon())
			.collect(Collectors.joining("|"));

		try {
			DistanceMatrixResponse response = googleDistanceService.fetchGoogleDistances(origins, destinations);
			if (response != null && !response.rows().isEmpty()) {
				return chooseBestHospital(hospitals, response);
			}
		} catch (Exception e) {
			System.err.println("Google API call failed: " + e.getMessage());
		}

		return new RoadResult(nearestGeo, distKm);
	}


	/**
	 * Choisit le meilleur hôpital d’après Google et met en cache
	 */
	private RoadResult chooseBestHospital(List<Hospital> hospitals, DistanceMatrixResponse response) {
		if (response == null || response.rows() == null || response.rows().isEmpty()) {
			// Fallback immédiat : on prend le premier
			Hospital fallback = hospitals.getFirst();
			return new RoadResult(fallback, Double.NaN);
		}

		List<DistanceMatrixResponse.Element> elements = response.rows().getFirst().elements();
		if (elements == null || elements.isEmpty()) {
			Hospital fallback = hospitals.getFirst();
			return new RoadResult(fallback, Double.NaN);
		}

		Hospital best = null;
		double bestKm = Double.MAX_VALUE;

		for (int i = 0; i < Math.min(elements.size(), hospitals.size()); i++) {
			DistanceMatrixResponse.Element e = elements.get(i);

			if (e != null && "OK".equalsIgnoreCase(e.status()) && e.distance() != null) {
				double km = e.distance().value() / 1000.0;
				if (km < bestKm) {
					bestKm = km;
					best = hospitals.get(i);
				}
			}
		}

		if (best == null) {
			// Aucun résultat valide de Google → fallback sur le premier
			best = hospitals.getFirst();
			bestKm = distanceKm(
				best.getLat(), best.getLon(),
				hospitals.getFirst().getLat(), hospitals.getFirst().getLon());
		}

		return new RoadResult(best, bestKm);
	}


	/**
	 * Résultat encapsulé
	 */
	private record RoadResult(Hospital hospital, double distanceKm) {

	}
}
