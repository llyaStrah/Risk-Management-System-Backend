package com.coursework.riskmanagement.infrastructure.security;

import com.coursework.riskmanagement.domain.model.Role;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.RoleRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
	
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final JwtTokenProvider jwtTokenProvider;
	
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
	                                    Authentication authentication) throws IOException, ServletException {
		
		OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
		
		String emailAttr = oAuth2User.getAttribute("email");
		String name = oAuth2User.getAttribute("name");
		String login = oAuth2User.getAttribute("login");
		
		// GitHub may not provide email, use login as fallback
		final String email;
		if (emailAttr == null || emailAttr.isEmpty()) {
			email = login + "@github.local";
			log.warn("GitHub user has no public email, using generated: {}", email);
		} else {
			email = emailAttr;
		}
		
		log.info("OAuth2 authentication successful for email: {}", email);
		
		final String userName = name != null ? name : login;
		
		// Find or create user
		User user = userRepository.findByEmail(email)
				.orElseGet(() -> createNewOAuth2User(email, userName));
		
		// Generate JWT token with user details
		String token = jwtTokenProvider.generateTokenForOAuth2User(user);
		
		// Redirect to frontend with token
		String redirectUrl = String.format("http://localhost:3000/oauth2/redirect?token=%s", token);
		
		log.info("Redirecting OAuth2 user to: {}", redirectUrl);
		getRedirectStrategy().sendRedirect(request, response, redirectUrl);
	}
	
	private User createNewOAuth2User(String email, String name) {
		log.info("Creating new OAuth2 user with email: {}", email);
		
		Role userRole = roleRepository.findByName("ROLE_USER")
				.orElseThrow(() -> new RuntimeException("Default role not found"));
		
		Set<Role> roles = new HashSet<>();
		roles.add(userRole);
		
		User newUser = User.builder()
				.username(name != null ? name : email.split("@")[0])
				.email(email)
				.password("") // OAuth2 users don't have password
				.roles(roles)
				.enabled(true)
				.createdAt(LocalDateTime.now())
				.build();
		
		return userRepository.save(newUser);
	}
}
