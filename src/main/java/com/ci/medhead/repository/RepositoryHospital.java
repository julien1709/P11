package com.ci.medhead.repository;

import com.ci.medhead.model.dao.Hospital;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryHospital extends DAORepository<Hospital, Long> {

}
