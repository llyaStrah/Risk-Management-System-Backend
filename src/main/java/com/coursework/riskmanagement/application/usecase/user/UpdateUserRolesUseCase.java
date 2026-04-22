package com.coursework.riskmanagement.application.usecase.user;

import com.coursework.riskmanagement.domain.model.Role;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.RoleRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UpdateUserRolesUseCase {
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;

	@Transactional
	public User execute(Long userId, Set<String> roleNames) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("User not found"));

		Set<Role> roles = new HashSet<>();
		for (String roleName : roleNames) {
			Role role = roleRepository.findByName(roleName)
					.orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
			roles.add(role);
		}

		user.setRoles(roles);
		return userRepository.save(user);
	}
}
