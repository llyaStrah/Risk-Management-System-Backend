package com.coursework.riskmanagement.domain.repository;

import com.coursework.riskmanagement.domain.model.Asset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface AssetRepository {
    Asset save(Asset asset);
    Optional<Asset> findById(Long id);
    List<Asset> findAll();
    Page<Asset> findAll(Pageable pageable);
    List<Asset> findByPortfolioId(Long portfolioId);
    Optional<Asset> findByTicker(String ticker);
    void deleteById(Long id);
    boolean existsById(Long id);
}
