package com.ci.medhead.model.dto;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DTORequest<T> implements Serializable {

	@JsonProperty("request")
	@JsonIgnoreProperties("id")
	private T request;
}
