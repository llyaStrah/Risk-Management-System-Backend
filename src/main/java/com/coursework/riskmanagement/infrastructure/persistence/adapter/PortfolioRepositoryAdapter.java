package com.coursework.riskmanagement.infrastructure.persistence.adapter;

import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.infrastructure.persistence.entity.PortfolioEntity;
import com.coursework.riskmanagement.infrastructure.persistence.repository.JpaPortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PortfolioRepositoryAdapter implements PortfolioRepository {
    private final JpaPortfolioRepository jpaPortfolioRepository;
    private final EntityMapper entityMapper;

    @Override
    public Portfolio save(Portfolio portfolio) {
        PortfolioEntity entity = entityMapper.toPortfolioEntity(portfolio);
        PortfolioEntity saved = jpaPortfolioRepository.save(entity);
        return entityMapper.toPortfolioDomain(saved);
    }

    @Override
    public Optional<Portfolio> findById(Long id) {
        return jpaPortfolioRepository.findByIdWithOwner(id)
                .map(entityMapper::toPortfolioDomain);
    }

    @Override
    public List<Portfolio> findAll() {
        return jpaPortfolioRepository.findAll().stream()
                .map(entityMapper::toPortfolioDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Page<Portfolio> findAll(Pageable pageable) {
        return jpaPortfolioRepository.findAll(pageable)
                .map(entityMapper::toPortfolioDomain);
    }

    @Override
    public List<Portfolio> findByOwnerId(Long ownerId) {
        return jpaPortfolioRepository.findByOwnerId(ownerId).stream()
                .map(entityMapper::toPortfolioDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaPortfolioRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaPortfolioRepository.existsById(id);
    }
}
