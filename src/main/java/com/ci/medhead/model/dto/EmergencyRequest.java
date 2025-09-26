package com.ci.medhead.model.dto;

import com.ci.medhead.model.dao.Specialty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmergencyRequest {

	@NotNull
	private Double latitude;
	@NotNull
	private Double longitude;
	@NotNull
	private Specialty specialty;

	@NotNull
	private String firstName;
	@NotNull
	private String lastName;
	@NotNull
	private String phoneNumber;
}
