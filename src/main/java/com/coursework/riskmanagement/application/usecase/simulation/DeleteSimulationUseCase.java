package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.domain.exception.SimulationNotFoundException;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteSimulationUseCase {
	private final SimulationRepository simulationRepository;

	@Transactional
	public void execute(Long id) {
		if (!simulationRepository.existsById(id)) {
			throw new SimulationNotFoundException("Simulation not found with id: " + id);
		}
		simulationRepository.deleteById(id);
	}
}
