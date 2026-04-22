package com.coursework.riskmanagement.presentation.controller;

import com.coursework.riskmanagement.application.dto.request.UpdateProfileRequest;
import com.coursework.riskmanagement.application.dto.response.UserResponse;
import com.coursework.riskmanagement.application.usecase.user.*;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.presentation.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
	
	private final GetCurrentUserUseCase getCurrentUserUseCase;
	private final UpdateProfileUseCase updateProfileUseCase;
	private final GetAllUsersUseCase getAllUsersUseCase;
	private final UpdateUserRolesUseCase updateUserRolesUseCase;
	private final DeleteUserUseCase deleteUserUseCase;
	private final UserMapper userMapper;
	
	@GetMapping("/me")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<UserResponse> getCurrentUser() {
		User user = getCurrentUserUseCase.execute();
		return ResponseEntity.ok(userMapper.toResponse(user));
	}
	
	@PutMapping("/me")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
		User user = updateProfileUseCase.execute(request);
		return ResponseEntity.ok(userMapper.toResponse(user));
	}
	
	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Page<UserResponse>> getAllUsers(Pageable pageable) {
		Page<User> users = getAllUsersUseCase.execute(pageable);
		return ResponseEntity.ok(users.map(userMapper::toResponse));
	}
	
	@PutMapping("/{id}/roles")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<UserResponse> updateUserRoles(
			@PathVariable Long id,
			@RequestBody Set<String> roles) {
		User user = updateUserRolesUseCase.execute(id, roles);
		return ResponseEntity.ok(userMapper.toResponse(user));
	}
	
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
		deleteUserUseCase.execute(id);
		return ResponseEntity.noContent().build();
	}
}
