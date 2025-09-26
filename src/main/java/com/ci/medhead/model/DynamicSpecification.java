package com.ci.medhead.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class DynamicSpecification {

	public static <T> Specification<T> filterByFields(Map<String, String> filters) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (filters != null) {
				filters.forEach((filterKey, value) -> {
					if (value == null || filterKey == null || filterKey.isBlank()) {
						return; // Ignorer les filtres invalides
					}

					boolean isLikeQuery = filterKey.startsWith("%"); // Vérifie si LIKE
					String fieldName = isLikeQuery ? filterKey.substring(1) : filterKey; // Supprime `%` si présent

					Path<Object> path;
					if (fieldName.contains(".")) { // Gérer les relations (ex: "machine.id")
						String[] fields = fieldName.split("\\.");
						path = root.get(fields[0]).get(fields[1]);
					} else {
						path = root.get(fieldName);
					}

					Predicate predicate;
					if (isLikeQuery) {
						predicate = criteriaBuilder.like(path.as(String.class), "%" + value + "%"); // LIKE si `%nom`
					} else {
						predicate = criteriaBuilder.equal(path, value); // Comparaison stricte sinon
					}

					predicates.add(predicate);
				});
			}

			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};
	}


}
