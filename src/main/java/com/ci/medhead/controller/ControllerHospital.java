package com.ci.medhead.controller;

import com.ci.medhead.model.dao.Hospital;
import com.ci.medhead.model.dto.DTOHospital;
import com.ci.medhead.service.ServiceHospital;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequestMapping("/hospital")
public class ControllerHospital extends GenericController<DTOHospital, Hospital, Long> {

	public ControllerHospital(ServiceHospital serviceHospital) {
		super(serviceHospital);
	}
}
