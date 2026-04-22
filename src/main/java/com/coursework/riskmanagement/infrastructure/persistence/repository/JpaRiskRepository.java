package com.coursework.riskmanagement.infrastructure.persistence.repository;

import com.coursework.riskmanagement.infrastructure.persistence.entity.RiskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaRiskRepository extends JpaRepository<RiskEntity, Long> {
    List<RiskEntity> findByPortfolioId(Long portfolioId);
}
