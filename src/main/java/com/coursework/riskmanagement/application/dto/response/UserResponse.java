package com.coursework.riskmanagement.application.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Builder
public class UserResponse {
	private Long id;
	private String username;
	private String email;
	private Set<String> roles;
	private boolean enabled;
	private LocalDateTime createdAt;
}
