package com.ci.medhead.controller;

import java.util.List;
import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dao.Specialty;
import com.ci.medhead.model.dto.DTOHospital;
import com.ci.medhead.service.ServiceHospital;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequestMapping("/hospital")
public class ControllerHospital extends GenericController<DTOHospital, Hospital, Long> {

	private final ServiceHospital serviceHospital;

	public ControllerHospital(ServiceHospital serviceHospital) {
		super(serviceHospital);
		this.serviceHospital = serviceHospital;
	}

	@GetMapping("/specialties")
	public List<String> getAvailableSpecialties() {
		return serviceHospital.getAllAvailableSpecialties();
	}
}
