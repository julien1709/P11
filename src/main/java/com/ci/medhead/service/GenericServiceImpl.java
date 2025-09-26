package com.ci.medhead.service;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import com.ci.medhead.model.DynamicSpecification;
import com.ci.medhead.model.dto.DTORequest;
import com.ci.medhead.model.dto.DTOResultList;
import com.ci.medhead.model.dto.DTOSortEnum;
import com.ci.medhead.repository.DAORepository;
import io.micrometer.common.util.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

public abstract class GenericServiceImpl<DTO, DAO, ID> implements GenericService<DTO, DAO, ID> {

	public final Function<DAO, DTO> entityToDtoMapper;
	protected final DAORepository<DAO, ID> repository;
	private final Function<DTO, DAO> dtoToEntityMapper;

	protected GenericServiceImpl(DAORepository<DAO, ID> repository,
		Function<DAO, DTO> entityToDtoMapper,
		Function<DTO, DAO> dtoToEntityMapper) {
		this.repository = repository;
		this.entityToDtoMapper = entityToDtoMapper;
		this.dtoToEntityMapper = dtoToEntityMapper;
	}

	@Override
	public DTO create(DTORequest<DTO> request) {
		DAO entity = dtoToEntityMapper.apply(request.getRequest());
		return entityToDtoMapper.apply(repository.save(entity));
	}

	@Override
	public DAO findEntityBy(String filterBy, String filterValue) {
		Specification<DAO> spec = DynamicSpecification.filterByFields(Map.of(filterBy, filterValue));
		return repository.findOne(spec)
			.orElseThrow(() -> new RuntimeException("Entity not found with filter_by: " + filterBy + " and filter value " + filterValue));
	}

	@Override
	public DTO findBy(String filterBy, String filterValue) {
		Specification<DAO> spec = DynamicSpecification.filterByFields(Map.of(filterBy, filterValue));
		return repository.findOne(spec)
			.map(entityToDtoMapper)
			.orElseThrow(() -> new RuntimeException("Entity not found with filter_by: " + filterBy + " and filter value " + filterValue));
	}

	@Override
	public DTO update(ID id, DTORequest<DTO> request) {
		DAO entity = repository.findById(id)
			.orElseThrow(() -> new RuntimeException("Entity not found with ID: " + id));
		DAO updatedEntity = dtoToEntityMapper.apply(request.getRequest());
		copyNonNullProperties(updatedEntity, entity);
		return entityToDtoMapper.apply(repository.save(entity));
	}

	@Override
	public DAO getEntityById(ID id) {
		return repository.findById(id)
			.orElseThrow(() -> new RuntimeException("Entity not found with ID: " + id));
	}

	@Override
	public DTO getById(ID id) {
		return repository.findById(id)
			.map(entityToDtoMapper)
			.orElseThrow(() -> new RuntimeException("Entity not found with ID: " + id));
	}

	@Override
	public List<DTO> findByIds(Collection<ID> ids) {
		if (ids == null || ids.isEmpty()) {
			return Collections.emptyList();
		}

		List<DAO> entities = repository.findAllById(ids);
		return entities.stream()
			.map(entityToDtoMapper)
			.toList();
	}


	private Map<String, String> cleanFilters(Map<String, String> filters) {
		if(filters == null) {
			return new HashMap<>();
		}
		Map<String, String> result = new HashMap<>(filters);
		result.remove("page");
		result.remove("size");
		result.remove("sortField");
		result.remove("sortDirection");
		return result;
	}

	@Override
	public DTOResultList<DTO> getAll(Integer page, Integer size, Map<String, String> filters, String sortField,
		DTOSortEnum sortDirection) {
		// Supprimer les paramètres connus de la map
		filters = cleanFilters(filters);

		// Définition du tri
		Sort sort = Sort.unsorted();
		if(StringUtils.isNotEmpty(sortField) && sortDirection != null) {
			sort = Sort.by(Sort.Direction.fromString(sortDirection.name()), sortField);
		}

		// Création du filtre dynamique
		Specification<DAO> spec = DynamicSpecification.filterByFields(filters);

		List<DAO> results;
		long totalElements;

		if(page == null || size == null) {
			// Si pas de pagination, appliquer juste le tri et récupérer tous les éléments
			results = repository.findAll(spec, sort);
			totalElements = results.size();
		} else {
			// Si pagination, récupérer une page avec tri
			Pageable pageable = PageRequest.of(page, size, sort);
			Page<DAO> pages = repository.findAll(spec, pageable);
			results = pages.getContent();
			totalElements = pages.getTotalElements();
		}

		// Conversion des résultats en DTO
		return DTOResultList.<DTO>builder()
			.content(results.stream().map(entityToDtoMapper).toList())
			.page((page != null) ? page + 1 : 1) // Si pas de pagination, considérer comme page 1
			.size((size != null) ? size : (int) totalElements) // Si pas paginé, renvoyer tout
			.totalElements(totalElements)
			.build();
	}

	@Override
	public boolean delete(ID id) {
		repository.deleteById(id);
		return !repository.existsById(id);
	}

	@Override
	public DAO save(DAO entity) {
		return repository.save(entity);
	}

	/**
	 * Méthode utilitaire pour copier les propriétés non nulles d'un objet à un autre.
	 */
	public void copyNonNullProperties(DAO source, DAO target) {
		BeanUtils.copyProperties(source, target, "id");
	}
}
