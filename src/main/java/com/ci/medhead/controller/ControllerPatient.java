package com.ci.medhead.controller;

import com.ci.medhead.model.dao.Patient;
import com.ci.medhead.model.dto.DTOPatient;
import com.ci.medhead.service.ServicePatient;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequestMapping("/patient")
public class ControllerPatient extends GenericController<DTOPatient, Patient, Long> {

	public ControllerPatient(ServicePatient servicePatient) {
		super(servicePatient);
	}
}
