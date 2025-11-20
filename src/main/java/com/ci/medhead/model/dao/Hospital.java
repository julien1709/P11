package com.ci.medhead.model.dao;

import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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
@Table(name = "hospital", indexes = {
	@Index(name = "idx_hospital_beds", columnList = "availableBeds"),
	@Index(name = "idx_hospital_location", columnList = "lat, lon")
})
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

	@Builder.Default
	@ManyToMany
	@JoinTable(
		name = "hospital_specialty_group",
		joinColumns = @JoinColumn(name = "id_hospital"),
		inverseJoinColumns = @JoinColumn(name = "specialty_group_id")
	)
	private Set<SpecialtyGroup> specialtyGroups = new HashSet<>();

	@Column(name = "availableBeds")
	private Integer availableBeds;
}
