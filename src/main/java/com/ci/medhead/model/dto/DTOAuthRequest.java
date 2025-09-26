package com.ci.medhead.model.dto;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DTOAuthRequest implements Serializable {

	@JsonProperty("username")
	private String username;

	@JsonProperty("password")
	private String password;
}

