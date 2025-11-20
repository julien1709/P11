package com.ci.medhead.repository;

import com.ci.medhead.model.dao.Specialty;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface RepositorySpecialty extends DAORepository<Specialty, Long> {

    @Query("""
        SELECT DISTINCT s.displayName
        FROM Hospital h
        JOIN h.specialtyGroups g
        JOIN g.specialties s
        WHERE h.availableBeds > 0
        ORDER BY LOWER(s.displayName)
    """)
    List<String> findAvailableSpecialties();

    Optional<Specialty> findSpecialtyByDisplayName(@NotNull String displayName);
}
