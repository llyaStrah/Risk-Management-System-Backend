package com.coursework.riskmanagement.application.usecase.user;

import com.coursework.riskmanagement.application.dto.request.UpdateProfileRequest;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateProfileUseCase {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public User execute(UpdateProfileRequest request) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));

		if (request.username() != null && !request.username().isBlank()) {
			user.setUsername(request.username());
		}

		if (request.email() != null && !request.email().isBlank()) {
			user.setEmail(request.email());
		}

		if (request.newPassword() != null && !request.newPassword().isBlank()) {
			if (request.currentPassword() == null || !passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
				throw new RuntimeException("Current password is incorrect");
			}
			user.setPassword(passwordEncoder.encode(request.newPassword()));
		}

		return userRepository.save(user);
	}
}
