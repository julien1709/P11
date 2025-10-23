package com.ci.medhead.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import com.ci.medhead.model.dao.Patient;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface RepositoryPatient extends DAORepository<Patient, Long> {

	@Modifying
	@Transactional
	@Query(value = """
    INSERT INTO patient (first_name, last_name, phone_number, arrival_date)
    VALUES (:firstName, :lastName, :phoneNumber, :arrivalDate)
    ON DUPLICATE KEY UPDATE id_patient = id_patient
    """, nativeQuery = true)
	void insertIfNotExists(
		@Param("firstName") String firstName,
		@Param("lastName") String lastName,
		@Param("phoneNumber") String phoneNumber,
		@Param("arrivalDate") LocalDateTime arrivalDate
	);

	Optional<Patient> findByFirstNameAndLastNameAndPhoneNumber(String firstName, String lastName, String phoneNumber);

	void deleteByArrivalDateBefore(LocalDateTime dateTime);
}
