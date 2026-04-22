package com.coursework.riskmanagement.domain.repository;

import com.coursework.riskmanagement.domain.model.Risk;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface RiskRepository {
    Risk save(Risk risk);
    Optional<Risk> findById(Long id);
    List<Risk> findAll();
    Page<Risk> findAll(Pageable pageable);
    List<Risk> findByPortfolioId(Long portfolioId);
    void deleteById(Long id);
    boolean existsById(Long id);
}
