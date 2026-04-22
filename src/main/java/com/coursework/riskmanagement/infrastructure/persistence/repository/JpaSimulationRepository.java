package com.coursework.riskmanagement.infrastructure.persistence.repository;

import com.coursework.riskmanagement.infrastructure.persistence.entity.SimulationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaSimulationRepository extends JpaRepository<SimulationEntity, Long> {
    List<SimulationEntity> findByPortfolioId(Long portfolioId);
    
    @Query("SELECT s FROM SimulationEntity s WHERE s.portfolio.owner.id = :userId")
    Page<SimulationEntity> findByPortfolioOwnerId(@Param("userId") Long userId, Pageable pageable);
}
