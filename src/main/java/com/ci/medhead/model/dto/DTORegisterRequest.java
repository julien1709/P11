package com.ci.medhead.model.dto;

import java.io.Serializable;
import com.ci.medhead.model.dao.Role;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DTORegisterRequest implements Serializable {

	@JsonProperty("username")
	private String username;

	@JsonProperty("password")
	private String password;

	@JsonProperty("companyId")
	private long companyId;

	@JsonProperty("role")
	private Role role;
}

