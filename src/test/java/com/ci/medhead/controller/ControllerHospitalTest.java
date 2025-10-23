package com.ci.medhead.controller;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;
import com.ci.medhead.service.ServiceHospital;
import com.ci.medhead.service.ServiceUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ControllerHospital.class)
class ControllerHospitalTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private ServiceHospital serviceHospital;

	@MockitoBean
	private ServiceUser serviceUser;

	@Test
	void getAvailableSpecialties_shouldReturnListOfSpecialties() throws Exception {
		// given
		List<String> specialties = Arrays.asList(
			"Allergie",
			"Cardiologie",
			"Chirurgie générale"
		);
		when(serviceHospital.getAllAvailableSpecialties()).thenReturn(specialties);

		// when & then
		mvc.perform(get("/hospital/specialties")
				.with(user("test").roles("USER")))
			.andExpect(status().isOk())
			.andExpect(content().contentType("application/json"))
			.andExpect(jsonPath("$.length()").value(3))
			.andExpect(jsonPath("$[0]").value("Allergie"))
			.andExpect(jsonPath("$[1]").value("Cardiologie"))
			.andExpect(jsonPath("$[2]").value("Chirurgie générale"));
	}

	@Test
	void getAvailableSpecialties_shouldReturnEmptyList_whenNoSpecialties() throws Exception {
		// given
		when(serviceHospital.getAllAvailableSpecialties()).thenReturn(List.of());

		// when & then
		mvc.perform(get("/hospital/specialties")
				.with(user("test").roles("USER")))
			.andExpect(status().isOk())
			.andExpect(content().contentType("application/json"))
			.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void getAvailableSpecialties_shouldReturnAllAvailableGroups() throws Exception {
		// given
		List<String> allSpecialties = Arrays.asList(
			"Anesthésie",
			"Cardiologie",
			"Chirurgie générale",
			"Dermatologie",
			"Neurologie",
			"Pédiatrie"
		);
		when(serviceHospital.getAllAvailableSpecialties()).thenReturn(allSpecialties);

		// when & then
		mvc.perform(get("/hospital/specialties")
				.with(user("test").roles("USER")))
			.andExpect(status().isOk())
			.andExpect(content().contentType("application/json"))
			.andExpect(jsonPath("$.length()").value(6))
			.andExpect(jsonPath("$[?(@=='Anesthésie')]").exists())
			.andExpect(jsonPath("$[?(@=='Cardiologie')]").exists())
			.andExpect(jsonPath("$[?(@=='Chirurgie générale')]").exists());
	}
}
