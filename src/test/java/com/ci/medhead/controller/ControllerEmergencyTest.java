package com.ci.medhead.controller;

import com.ci.medhead.model.dto.EmergencyRequest;
import com.ci.medhead.model.dto.EmergencyResponse;
import com.ci.medhead.model.dao.Specialty;
import com.ci.medhead.service.ServiceEmergency;
import com.ci.medhead.service.ServiceUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(ControllerEmergency.class)
class ControllerEmergencyTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private ServiceEmergency service;

    @MockitoBean
    private ServiceUser serviceUser;


    @Test
    void routeOk() throws Exception {
        EmergencyResponse mock = new EmergencyResponse(1L, "Fred Brooks", 0.42, true);
        when(service.routeAndReserve(any(EmergencyRequest.class))).thenReturn(mock);

        EmergencyRequest req = new EmergencyRequest(
            48.8566, 2.3522, Specialty.CARDIOLOGY.getDisplayName(),
            "Test", "Test", "0606060606"
        );

        mvc.perform(post("/emergencies/route")
                .with(csrf())
                .with(user("test").roles("USER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.hospitalId").value(1))
            .andExpect(jsonPath("$.hospitalName").value("Fred Brooks"))
            .andExpect(jsonPath("$.reserved").value(true));
    }

    @Test
    void routeUnavailableReturns503() throws Exception {
        EmergencyResponse mock = new EmergencyResponse(null, null, Double.NaN, false);
        when(service.routeAndReserve(any(EmergencyRequest.class))).thenReturn(mock);

        EmergencyRequest req = new EmergencyRequest(
            48.0, 2.0, Specialty.CARDIOLOGY.getDisplayName(),
            "Test", "Test", "0606060606"
        );

        mvc.perform(post("/emergencies/route")
                .with(csrf())
                .with(user("test").roles("USER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
            .andExpect(status().isServiceUnavailable());
    }

    @Test
    void invalidPhoneReturns400() throws Exception {
        when(service.routeAndReserve(any(EmergencyRequest.class)))
            .thenThrow(new IllegalArgumentException("Invalid phone number"));

        EmergencyRequest req = new EmergencyRequest(
            48.8566, 2.3522, Specialty.CARDIOLOGY.getDisplayName(),
            "Jean", "Dupont", "abc" // téléphone invalide
        );

        mvc.perform(post("/emergencies/route")
                .with(csrf())
                .with(user("test").roles("USER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Invalid phone number"));
    }

    @Test
    void unexpectedErrorReturns500() throws Exception {
        when(service.routeAndReserve(any(EmergencyRequest.class)))
            .thenThrow(new RuntimeException("Unexpected error"));

        EmergencyRequest req = new EmergencyRequest(
            48.8566, 2.3522, Specialty.CARDIOLOGY.getDisplayName(),
            "Jean", "Dupont", "0606060606"
        );

        mvc.perform(post("/emergencies/route")
                .with(csrf())
                .with(user("test").roles("USER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
            .andExpect(status().isInternalServerError())
            .andExpect(content().string("Unexpected error"));
    }
}
