package com.coursework.riskmanagement.infrastructure.persistence.repository;

import com.coursework.riskmanagement.infrastructure.persistence.entity.AssetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaAssetRepository extends JpaRepository<AssetEntity, Long> {
    List<AssetEntity> findByPortfolioId(Long portfolioId);
    Optional<AssetEntity> findByTicker(String ticker);
}
