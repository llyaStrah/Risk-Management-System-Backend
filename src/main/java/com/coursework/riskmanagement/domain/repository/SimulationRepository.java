package com.coursework.riskmanagement.domain.repository;

import com.coursework.riskmanagement.domain.model.Simulation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface SimulationRepository {
    Simulation save(Simulation simulation);
    Optional<Simulation> findById(Long id);
    List<Simulation> findAll();
    Page<Simulation> findAll(Pageable pageable);
    List<Simulation> findByPortfolioId(Long portfolioId);
    void deleteById(Long id);
    boolean existsById(Long id);
}
