package com.coursework.riskmanagement.infrastructure.persistence.adapter;

import com.coursework.riskmanagement.domain.model.SimulationResult;
import com.coursework.riskmanagement.domain.repository.SimulationResultRepository;
import com.coursework.riskmanagement.infrastructure.persistence.entity.SimulationResultEntity;
import com.coursework.riskmanagement.infrastructure.persistence.repository.JpaSimulationResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SimulationResultRepositoryAdapter implements SimulationResultRepository {
	private final JpaSimulationResultRepository jpaSimulationResultRepository;
	private final EntityMapper entityMapper;

	@Override
	public SimulationResult save(SimulationResult result) {
		SimulationResultEntity entity = entityMapper.toSimulationResultEntity(result);
		SimulationResultEntity saved = jpaSimulationResultRepository.save(entity);
		return entityMapper.toSimulationResultDomain(saved);
	}

	@Override
	public Optional<SimulationResult> findById(Long id) {
		return jpaSimulationResultRepository.findById(id)
				.map(entityMapper::toSimulationResultDomain);
	}

	@Override
	public Optional<SimulationResult> findBySimulationId(Long simulationId) {
		return jpaSimulationResultRepository.findBySimulationId(simulationId)
				.map(entityMapper::toSimulationResultDomain);
	}

	@Override
	public void deleteById(Long id) {
		jpaSimulationResultRepository.deleteById(id);
	}
}
