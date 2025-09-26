package com.ci.medhead.model.dao;

import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "hospital")
public class Hospital {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_hospital")
	private long id;

	@Column(name = "name")
	private String name;

	@Column(name = "lat")
	private double lat;

	@Column(name = "lon")
	private double lon;

	@Column(name = "specialities")
	private Set<Specialty> specialties;

	@Column(name = "availableBeds")
	private Integer availableBeds;

	public boolean reserveOneBed() {
		if (availableBeds > 0) {
			availableBeds--;
			return true;
		}
		return false;
	}
}
