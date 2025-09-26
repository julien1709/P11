package com.ci.medhead.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.ci.medhead.model.dto.DTORequest;
import com.ci.medhead.model.dto.DTOResultList;
import com.ci.medhead.model.dto.DTOSortEnum;

public interface GenericService<DTO, DAO, ID> {

	DTO create(DTORequest<DTO> request);

	DTO update(ID id, DTORequest<DTO> request);

	DTO getById(ID id);

	List<DTO> findByIds(Collection<ID> ids);

	DTO findBy(String filterBy, String filterValue);

	DAO findEntityBy(String filterBy, String filterValue);

	DAO getEntityById(ID id);

	DTOResultList<DTO> getAll(Integer page, Integer size, Map<String, String> filters, String sortField, DTOSortEnum sortDirection);

	boolean delete(ID id);

	DAO save(DAO entity);
}
