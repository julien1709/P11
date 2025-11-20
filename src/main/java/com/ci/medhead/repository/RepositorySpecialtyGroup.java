package com.ci.medhead.repository;

import com.ci.medhead.model.dao.SpecialtyGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RepositorySpecialtyGroup extends JpaRepository<SpecialtyGroup, Long> {
    Optional<SpecialtyGroup> findByName(String name);
}
