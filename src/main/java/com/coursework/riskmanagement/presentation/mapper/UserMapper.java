package com.coursework.riskmanagement.presentation.mapper;

import com.coursework.riskmanagement.application.dto.response.UserResponse;
import com.coursework.riskmanagement.domain.model.Role;
import com.coursework.riskmanagement.domain.model.User;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {
	
	public UserResponse toResponse(User user) {
		return UserResponse.builder()
				.id(user.getId())
				.username(user.getUsername())
				.email(user.getEmail())
				.roles(user.getRoles().stream()
						.map(Role::getName)
						.collect(Collectors.toSet()))
				.enabled(user.isEnabled())
				.createdAt(user.getCreatedAt())
				.build();
	}
}
