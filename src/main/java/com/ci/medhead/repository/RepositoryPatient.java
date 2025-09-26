package com.ci.medhead.repository;

import java.util.Optional;
import com.ci.medhead.model.dao.Patient;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryPatient extends DAORepository<Patient, Long> {

	Optional<Patient> findByFirstNameAndLastNameAndPhoneNumber(String firstName, String lastName, String phoneNumber);
}
