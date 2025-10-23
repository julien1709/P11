package com.ci.medhead.controller;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.ci.medhead.model.dto.DTORequest;
import com.ci.medhead.model.dto.DTOResultList;
import com.ci.medhead.model.dto.DTOSortEnum;
import com.ci.medhead.service.GenericService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@CrossOrigin
public abstract class GenericController<DTO, DAO, ID> {

	protected final GenericService<DTO, DAO, ID> service;

	protected GenericController(GenericService<DTO, DAO, ID> service) {
		this.service = service;
	}

	@PostMapping("/")
	public DTO create(@RequestBody DTORequest<DTO> request) {
		return service.create(request);
	}

	@PatchMapping("/{id}")
	public DTO update(@PathVariable ID id, @RequestBody DTORequest<DTO> request) {
		return service.update(id, request);
	}

	@GetMapping("/{id}")
	public DTO getById(@PathVariable ID id) {
		return service.getById(id);
	}

	@GetMapping("/findByIds")
	public List<DTO> findByIds(@RequestParam(name = "ids") Collection<ID> ids) {
		return service.findByIds(ids);
	}

	@GetMapping("/findBy")
	public DTO findBy(@RequestParam(name = "filter_by") String filterBy, @RequestParam(name = "filter_value") String filterValue) {
		return service.findBy(filterBy, filterValue);
	}

	@GetMapping("/list")
	public DTOResultList<DTO> getAll(@RequestParam(required = false) Integer page,
		@RequestParam(required = false) Integer size,
		@RequestParam Map<String, String> filters, // Capture tous les filtres dynamiques
		@RequestParam(required = false) String sortField,
		@RequestParam(required = false) DTOSortEnum sortDirection) {
		return service.getAll(page, size, filters, sortField, sortDirection);
	}

	@DeleteMapping("/{id}")
	public boolean delete(@PathVariable ID id) {
		return service.delete(id);
	}
}
