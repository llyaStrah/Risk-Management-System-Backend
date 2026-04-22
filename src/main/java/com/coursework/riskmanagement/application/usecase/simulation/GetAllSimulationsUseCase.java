package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAllSimulationsUseCase {
	private final SimulationRepository simulationRepository;

	@Transactional(readOnly = true)
	public Page<Simulation> execute(Pageable pageable) {
		return simulationRepository.findAll(pageable);
	}
}
