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

	@Value("${google.api.key}")
	private String googleApiKey;

	public ServiceEmergency(RepositoryHospital repositoryHospital, GoogleDistanceService googleDistanceService,
		ServicePatient servicePatient) {
		this.repositoryHospital = repositoryHospital;
		this.googleDistanceService = googleDistanceService;
		this.servicePatient = servicePatient;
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

		List<Hospital> candidates = repositoryHospital.findNearestHospitals(
			req.getLatitude(), req.getLongitude(),
			Specialty.fromDisplayName(req.getSpecialty()).getGroup().name()
		);
		if (candidates.isEmpty()) {
			return new EmergencyResponse(null, null, Double.NaN, false);
		}

		RoadResult result = getNearestByRoad(req, candidates);
		Hospital chosen = result.hospital();

		int updated = repositoryHospital.decrementAvailableBedIfPossible(chosen.getId());
		boolean reserved = updated > 0;

		if (reserved) {
			CompletableFuture.runAsync(() ->
					servicePatient.findByNameOrCreate(req.getFirstName(), req.getLastName(), req.getPhoneNumber()),
				VIRTUAL_EXECUTOR
			);
		}

		return new EmergencyResponse(chosen.getId(), chosen.getName(), result.distanceKm(), reserved);
	}


	private RoadResult getNearestByRoad(EmergencyRequest req, List<Hospital> hospitals) {
		String origins = req.getLatitude() + "," + req.getLongitude();
		String destinations = hospitals.stream()
			.map(h -> h.getLat() + "," + h.getLon())
			.collect(Collectors.joining("|"));

		try {
			DistanceMatrixResponse response = googleDistanceService.fetchGoogleDistances(origins, destinations);
			if(response != null && !response.rows().isEmpty()) {
				return chooseBestHospital(hospitals, response);
			}
		} catch(Exception e) {
			System.err.println("Google API call failed: " + e.getMessage());
		}

		return getBestByHaversine(req, hospitals);
	}

	/**
	 * Choisit le meilleur hôpital d’après Google et met en cache
	 */
	private RoadResult chooseBestHospital(List<Hospital> hospitals, DistanceMatrixResponse response) {
		List<DistanceMatrixResponse.Element> elements = response.rows().getFirst().elements();

		Hospital best = hospitals.getFirst();
		double bestKm = Double.MAX_VALUE;

		for(int i = 0; i < elements.size(); i++) {
			DistanceMatrixResponse.Element e = elements.get(i);
			if("OK".equals(e.status()) && e.distance() != null) {
				double km = e.distance().value() / 1000.0;

				if(km < bestKm) {
					bestKm = km;
					best = hospitals.get(i);
				}
			}
		}
		return new RoadResult(best, bestKm);
	}

	/**
	 * Fallback Haversine
	 */
	private RoadResult getBestByHaversine(EmergencyRequest req, List<Hospital> hospitals) {
		Hospital best = hospitals.stream()
			.min(Comparator.comparingDouble(h ->
				distanceKm(req.getLatitude(), req.getLongitude(), h.getLat(), h.getLon())))
			.orElse(hospitals.getFirst());

		double dist = distanceKm(req.getLatitude(), req.getLongitude(), best.getLat(), best.getLon());
		return new RoadResult(best, dist);
	}

	/**
	 * Résultat encapsulé
	 */
	private record RoadResult(Hospital hospital, double distanceKm) {

	}
}
