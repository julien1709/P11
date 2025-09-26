package com.ci.medhead.service;

import com.ci.medhead.config.JwtUtil;
import com.ci.medhead.exception.PasswordMismatchException;
import com.ci.medhead.exception.UserNotFoundException;
import com.ci.medhead.model.dao.Role;
import com.ci.medhead.model.dao.User;
import com.ci.medhead.model.dto.DTOAuthRequest;
import com.ci.medhead.model.dto.DTORegisterRequest;
import com.ci.medhead.model.dto.DTOToken;
import com.ci.medhead.model.dto.DTOUser;
import com.ci.medhead.repository.RepositoryUser;
import jakarta.annotation.PostConstruct;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ServiceUser extends GenericServiceImpl<DTOUser, User, Long> implements UserDetailsService {

	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	private final RepositoryUser repositoryUser;
	private final JwtUtil jwtUtil;

	public ServiceUser(RepositoryUser repositoryUser, JwtUtil jwtUtil) {
		super(repositoryUser,
			user -> DTOUser.builder()
				.email(user.getEmail())
				.id(user.getId())
				.username(user.getUsername())
				.role(user.getRole())
				.build(),
			dtoUser -> User.builder()
				.email(dtoUser.getEmail())
				.role(dtoUser.getRole())
				.build());
		this.repositoryUser = repositoryUser;
		this.jwtUtil = jwtUtil;
	}

	@PostConstruct
	public void seed() {
		User user = repositoryUser.findByUsername("changeme").orElse(null);
		if (user == null) {
			user = User.builder()
				.role(Role.ADMIN)
				.email("changeme@changeme.fr")
				.username("changeme")
				.password(passwordEncoder.encode("changeme"))
				.build();
			repositoryUser.save(user);
		}
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = repositoryUser.findByUsername(username)
			.orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

		return org.springframework.security.core.userdetails.User
			.withUsername(user.getUsername())
			.password(user.getPassword())
			.roles(user.getRole().name())
			.build();
	}

	@Transactional
	public DTOToken register(DTORegisterRequest registerRequest) {
		User user = User.builder()
			.username(registerRequest.getUsername())
			.password(passwordEncoder.encode(registerRequest.getPassword()))
			.role(registerRequest.getRole())
			.build();
		repositoryUser.save(user);
		return login(DTOAuthRequest.builder().username(registerRequest.getUsername()).password(registerRequest.getPassword()).build());
	}

	public DTOToken login(DTOAuthRequest authRequest) {
		User user = repositoryUser.findByUsername(authRequest.getUsername())
			.orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé"));

		if(!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
			throw new PasswordMismatchException("Mot de passe incorrect");
		}

		return DTOToken.builder().token(jwtUtil.generateToken(user.getUsername())).build();
	}

	public DTOUser getCurrentUser() {
		return getUserProfile(SecurityContextHolder.getContext().getAuthentication().getName());
	}

	public DTOUser getUserProfile(String username) {
		return repositoryUser.findByUsername(username)
			.map(entityToDtoMapper)
			.orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
	}
}
