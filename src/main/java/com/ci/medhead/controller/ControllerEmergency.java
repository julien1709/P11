package com.ci.medhead.controller;

import com.ci.medhead.model.dto.EmergencyRequest;
import com.ci.medhead.model.dto.EmergencyResponse;
import com.ci.medhead.service.ServiceEmergency;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/emergencies")
public class ControllerEmergency {

    private final ServiceEmergency serviceEmergency;

    public ControllerEmergency(ServiceEmergency serviceEmergency) {
        this.serviceEmergency = serviceEmergency;
    }

    @PostMapping("/route")
    public ResponseEntity<EmergencyResponse> route(@Valid @RequestBody EmergencyRequest request) {
        EmergencyResponse resp = serviceEmergency.routeAndReserve(request);
        if (!resp.isReserved()) {
            return ResponseEntity.status(503).body(resp); // pas de lit réservé
        }
        return ResponseEntity.ok(resp);
    }
}
