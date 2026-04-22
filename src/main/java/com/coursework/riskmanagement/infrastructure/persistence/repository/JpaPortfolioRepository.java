package com.coursework.riskmanagement.infrastructure.persistence.repository;

import com.coursework.riskmanagement.infrastructure.persistence.entity.PortfolioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaPortfolioRepository extends JpaRepository<PortfolioEntity, Long> {
    List<PortfolioEntity> findByOwnerId(Long ownerId);
}
