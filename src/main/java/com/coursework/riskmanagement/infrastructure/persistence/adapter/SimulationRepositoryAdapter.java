package com.coursework.riskmanagement.infrastructure.persistence.adapter;

import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import com.coursework.riskmanagement.infrastructure.persistence.entity.SimulationEntity;
import com.coursework.riskmanagement.infrastructure.persistence.repository.JpaSimulationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SimulationRepositoryAdapter implements SimulationRepository {
    private final JpaSimulationRepository jpaSimulationRepository;
    private final EntityMapper entityMapper;

    @Override
    public Simulation save(Simulation simulation) {
        SimulationEntity entity = entityMapper.toSimulationEntity(simulation);
        SimulationEntity saved = jpaSimulationRepository.save(entity);
        return entityMapper.toSimulationDomain(saved);
    }

    @Override
    public Optional<Simulation> findById(Long id) {
        return jpaSimulationRepository.findById(id)
                .map(entityMapper::toSimulationDomain);
    }

    @Override
    public List<Simulation> findAll() {
        return jpaSimulationRepository.findAll().stream()
                .map(entityMapper::toSimulationDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Page<Simulation> findAll(Pageable pageable) {
        return jpaSimulationRepository.findAll(pageable)
                .map(entityMapper::toSimulationDomain);
    }

    public Page<Simulation> findByPortfolioOwnerId(Long userId, Pageable pageable) {
        return jpaSimulationRepository.findByPortfolioOwnerId(userId, pageable)
                .map(entityMapper::toSimulationDomain);
    }

    @Override
    public List<Simulation> findByPortfolioId(Long portfolioId) {
        return jpaSimulationRepository.findByPortfolioId(portfolioId).stream()
                .map(entityMapper::toSimulationDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaSimulationRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaSimulationRepository.existsById(id);
    }
}
