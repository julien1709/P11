package com.ci.medhead.repository;

import java.util.Optional;
import com.ci.medhead.model.dao.User;

public interface RepositoryUser extends DAORepository<User, Long> {

	Optional<User> findByUsername(String username);
}
