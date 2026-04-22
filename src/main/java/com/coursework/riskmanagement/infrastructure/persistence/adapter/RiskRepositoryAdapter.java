package com.coursework.riskmanagement.infrastructure.persistence.adapter;

import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import com.coursework.riskmanagement.infrastructure.persistence.entity.RiskEntity;
import com.coursework.riskmanagement.infrastructure.persistence.repository.JpaRiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RiskRepositoryAdapter implements RiskRepository {
    private final JpaRiskRepository jpaRiskRepository;
    private final EntityMapper entityMapper;

    @Override
    public Risk save(Risk risk) {
        RiskEntity entity = entityMapper.toRiskEntity(risk);
        RiskEntity saved = jpaRiskRepository.save(entity);
        return entityMapper.toRiskDomain(saved);
    }

    @Override
    public Optional<Risk> findById(Long id) {
        return jpaRiskRepository.findById(id)
                .map(entityMapper::toRiskDomain);
    }

    @Override
    public List<Risk> findAll() {
        return jpaRiskRepository.findAll().stream()
                .map(entityMapper::toRiskDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Page<Risk> findAll(Pageable pageable) {
        return jpaRiskRepository.findAll(pageable)
                .map(entityMapper::toRiskDomain);
    }

    @Override
    public List<Risk> findByPortfolioId(Long portfolioId) {
        return jpaRiskRepository.findByPortfolioId(portfolioId).stream()
                .map(entityMapper::toRiskDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaRiskRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRiskRepository.existsById(id);
    }
}
