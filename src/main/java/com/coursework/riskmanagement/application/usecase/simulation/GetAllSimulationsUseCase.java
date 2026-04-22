package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import com.coursework.riskmanagement.infrastructure.persistence.adapter.SimulationRepositoryAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAllSimulationsUseCase {
	private final SimulationRepositoryAdapter simulationRepositoryAdapter;
	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public Page<Simulation> execute(Pageable pageable) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		// ANALYST and ADMIN can see all simulations, USER sees only their own
		boolean isAnalystOrAdmin = user.getRoles().stream()
				.anyMatch(role -> role.getName().equals("ROLE_ANALYST") || role.getName().equals("ROLE_ADMIN"));
		
		if (isAnalystOrAdmin) {
			return simulationRepositoryAdapter.findAll(pageable);
		}
		
		return simulationRepositoryAdapter.findByPortfolioOwnerId(user.getId(), pageable);
	}
}
