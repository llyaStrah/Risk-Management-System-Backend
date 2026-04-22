package com.coursework.riskmanagement.infrastructure.persistence.repository;

import com.coursework.riskmanagement.infrastructure.persistence.entity.SimulationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaSimulationRepository extends JpaRepository<SimulationEntity, Long> {
    List<SimulationEntity> findByPortfolioId(Long portfolioId);
}
