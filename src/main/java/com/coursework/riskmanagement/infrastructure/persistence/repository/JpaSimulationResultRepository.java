package com.coursework.riskmanagement.infrastructure.persistence.repository;

import com.coursework.riskmanagement.infrastructure.persistence.entity.SimulationResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaSimulationResultRepository extends JpaRepository<SimulationResultEntity, Long> {
	Optional<SimulationResultEntity> findBySimulationId(Long simulationId);
}
