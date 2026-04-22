package com.coursework.riskmanagement.infrastructure.persistence.repository;

import com.coursework.riskmanagement.infrastructure.persistence.entity.PortfolioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaPortfolioRepository extends JpaRepository<PortfolioEntity, Long> {
    List<PortfolioEntity> findByOwnerId(Long ownerId);
    
    @Query("SELECT p FROM PortfolioEntity p LEFT JOIN FETCH p.owner WHERE p.id = :id")
    Optional<PortfolioEntity> findByIdWithOwner(@Param("id") Long id);
}
