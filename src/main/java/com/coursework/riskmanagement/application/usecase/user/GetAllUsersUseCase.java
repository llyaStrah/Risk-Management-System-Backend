package com.coursework.riskmanagement.application.usecase.user;

import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAllUsersUseCase {
	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public Page<User> execute(Pageable pageable) {
		return userRepository.findAll(pageable);
	}
}
