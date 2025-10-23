package com.ci.medhead.repository;

import java.util.List;
import com.ci.medhead.model.dao.Hospital;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryHospital extends DAORepository<Hospital, Long> {

	@Query(value = """
    SELECT h.*, 
           (6371 * acos(
                cos(radians(:lat)) * cos(radians(h.lat)) *
                cos(radians(h.lon) - radians(:lon)) +
                sin(radians(:lat)) * sin(radians(h.lat))
           )) AS distance_km
    FROM hospital h
    WHERE h.available_beds > 0
    AND h.speciality_groups LIKE %:specialtyGroup%
    ORDER BY distance_km ASC
    LIMIT 3
    """, nativeQuery = true)
	List<Hospital> findNearestHospitals(
		@Param("lat") double lat,
		@Param("lon") double lon,
		@Param("specialtyGroup") String specialtyGroup
	);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(value = "UPDATE hospital SET available_beds = available_beds - 1 WHERE id_hospital = :id AND available_beds > 0", nativeQuery = true)
	int decrementAvailableBedIfPossible(@Param("id") long id);
}
