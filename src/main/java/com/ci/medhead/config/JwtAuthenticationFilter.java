package com.ci.medhead.config;

import java.io.IOException;
import java.security.Key;
import java.util.Arrays;
import com.ci.medhead.service.ServiceUser;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	public static final String SECRET_KEY = "mySuperSecretKey12345678901234567890"; // Minimum 32 caractères
	private final ServiceUser serviceUser;
	private final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

	public JwtAuthenticationFilter(ServiceUser serviceUser) {
		this.serviceUser = serviceUser;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request,
		HttpServletResponse response,
		FilterChain filterChain) throws ServletException, IOException {
		if(shouldNotFilter(request)) {
			filterChain.doFilter(request, response);
			return;
		}

		final String authHeader = request.getHeader("Authorization");
		final String jwt;
		final String username;

		if(authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		jwt = authHeader.substring(7);

		try {
			username = Jwts.parserBuilder()
				.setSigningKey(key)
				.build()
				.parseClaimsJws(jwt)
				.getBody()
				.getSubject();

			if(username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
				UserDetails userDetails = serviceUser.loadUserByUsername(username);

				UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
					userDetails, null, userDetails.getAuthorities()
				);
				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
		} catch(ExpiredJwtException e) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Le token a expiré");
			return;
		} catch(Exception e) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token invalide");
			return;
		}

		filterChain.doFilter(request, response);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getRequestURI();
		return Arrays.stream(ConfigSecurity.PUBLIC_ENDPOINTS)
			.anyMatch(path::contains);
	}
}

