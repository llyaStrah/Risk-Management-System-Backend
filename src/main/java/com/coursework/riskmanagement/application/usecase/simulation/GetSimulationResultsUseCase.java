package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.domain.exception.InvalidSimulationException;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetSimulationResultsUseCase {
    private final SimulationRepository simulationRepository;

    @Transactional(readOnly = true)
    public Simulation execute(Long id) {
        return simulationRepository.findById(id)
                .orElseThrow(() -> new InvalidSimulationException("Simulation not found with id: " + id));
    }
}
