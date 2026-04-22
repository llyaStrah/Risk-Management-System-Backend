package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.application.util.OwnershipValidator;
import com.coursework.riskmanagement.domain.exception.SimulationNotFoundException;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteSimulationUseCase {
	private final SimulationRepository simulationRepository;
	private final UserRepository userRepository;

	@Transactional
	public void execute(Long id) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		Simulation simulation = simulationRepository.findById(id)
				.orElseThrow(() -> new SimulationNotFoundException("Simulation not found with id: " + id));
		
		// ADMIN can delete any simulation, others can only delete their own
		boolean isAdmin = user.getRoles().stream()
				.anyMatch(role -> role.getName().equals("ROLE_ADMIN"));
		
		if (!isAdmin) {
			OwnershipValidator.validateSimulationOwnership(simulation, user);
		}
		
		simulationRepository.deleteById(id);
	}
}
