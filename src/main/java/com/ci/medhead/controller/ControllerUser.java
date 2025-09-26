package com.ci.medhead.controller;

import com.ci.medhead.model.dto.DTOAuthRequest;
import com.ci.medhead.model.dto.DTORegisterRequest;
import com.ci.medhead.model.dto.DTOToken;
import com.ci.medhead.model.dto.DTOUser;
import com.ci.medhead.service.ServiceUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequestMapping("/user")
public class ControllerUser {

	private final ServiceUser serviceUser;

	public ControllerUser(ServiceUser serviceUser) {
		this.serviceUser = serviceUser;
	}

	@PostMapping("/register")
	public DTOToken register(@RequestBody DTORegisterRequest registerRequest) {
		return serviceUser.register(registerRequest);
	}

	@PostMapping("/login")
	public DTOToken login(@RequestBody DTOAuthRequest authRequest) {
		return serviceUser.login(authRequest);
	}

	@GetMapping("/profile")
	public DTOUser getUserProfile(@AuthenticationPrincipal User user) {
		return serviceUser.getUserProfile(user.getUsername());
	}
}

