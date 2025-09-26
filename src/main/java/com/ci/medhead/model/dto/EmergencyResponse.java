package com.ci.medhead.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyResponse {

	private Long hospitalId;
	private String hospitalName;
	private double distanceKm;
	private boolean reserved;
}
