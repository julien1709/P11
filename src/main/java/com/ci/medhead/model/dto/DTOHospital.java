package com.ci.medhead.model.dto;

import java.io.Serializable;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import com.ci.medhead.model.dao.Role;
import com.ci.medhead.model.dao.Specialty;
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
public class DTOHospital implements Serializable {

	@JsonProperty("id")
	private long id;

	@JsonProperty("name")
	private String name;

	@JsonProperty("lat")
	private Double lat;

	@JsonProperty("lon")
	private Double lon;

	@JsonProperty("specialities")
	private Set<Specialty> specialities;

	@Column(name = "availableBeds")
	private Integer availableBeds;

}
