package com.ci.medhead.model.dto;

import java.io.Serializable;
import java.util.Set;
import com.ci.medhead.model.dao.SpecialtyGroup;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DTOSpecialty implements Serializable {

	@JsonProperty("id")
	private long id;

	@JsonProperty("displayName")
	private String name;

	@JsonProperty("id_group")
	private Long idGroup;
}
