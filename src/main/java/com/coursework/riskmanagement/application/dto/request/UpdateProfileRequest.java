package com.coursework.riskmanagement.application.dto.request;

import jakarta.validation.constraints.Email;

public record UpdateProfileRequest(
		String username,
		
		@Email(message = "Invalid email format")
		String email,
		
		String currentPassword,
		String newPassword
) {}
