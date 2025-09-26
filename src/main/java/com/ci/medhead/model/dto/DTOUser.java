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
public class DTOUser implements Serializable {

	@JsonProperty("id")
	private long id;

	@JsonProperty("username")
	private String username;

	@JsonProperty("role")
	private Role role;

	@JsonProperty("email")
	private String email;

	@JsonProperty("companyId")
	private Long companyId;
}
