package com.coursework.riskmanagement.domain.repository;

import com.coursework.riskmanagement.domain.model.SimulationResult;

import java.util.Optional;

public interface SimulationResultRepository {
	SimulationResult save(SimulationResult result);
	Optional<SimulationResult> findById(Long id);
	Optional<SimulationResult> findBySimulationId(Long simulationId);
	void deleteById(Long id);
}
