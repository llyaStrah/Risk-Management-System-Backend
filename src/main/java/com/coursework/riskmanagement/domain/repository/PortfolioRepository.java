package com.coursework.riskmanagement.domain.repository;

import com.coursework.riskmanagement.domain.model.Portfolio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PortfolioRepository {
    Portfolio save(Portfolio portfolio);
    Optional<Portfolio> findById(Long id);
    List<Portfolio> findAll();
    Page<Portfolio> findAll(Pageable pageable);
    List<Portfolio> findByOwnerId(Long ownerId);
    void deleteById(Long id);
    boolean existsById(Long id);
}
