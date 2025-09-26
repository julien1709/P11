package com.ci.medhead.model.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DTOResultList<T> {
	private List<T> content;
	private int page;
	private int size;
	private long totalElements;
	private int totalPages;
}
