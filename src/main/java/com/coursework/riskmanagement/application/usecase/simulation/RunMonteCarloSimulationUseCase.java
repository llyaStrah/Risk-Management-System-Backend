package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.application.dto.request.SimulationRequest;
import com.coursework.riskmanagement.application.service.MonteCarloSimulationService;
import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.model.SimulationResult;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import com.coursework.riskmanagement.domain.repository.SimulationResultRepository;
import com.coursework.riskmanagement.domain.valueobject.MonteCarloParameters;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RunMonteCarloSimulationUseCase {
    private final SimulationRepository simulationRepository;
    private final SimulationResultRepository simulationResultRepository;
    private final PortfolioRepository portfolioRepository;
    private final MonteCarloSimulationService monteCarloService;

    @Transactional
    public Simulation execute(SimulationRequest request) {
        Portfolio portfolio = portfolioRepository.findById(request.portfolioId())
                .orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

        MonteCarloParameters parameters = new MonteCarloParameters(
                request.iterations(),
                request.timeHorizon(),
                request.confidenceLevel(),
                request.distributionType() != null ? request.distributionType() : "NORMAL"
        );

        Simulation simulation = Simulation.builder()
                .name(request.name())
                .type(Simulation.SimulationType.valueOf(request.type()))
                .parameters(parameters)
                .portfolio(portfolio)
                .status(Simulation.SimulationStatus.RUNNING)
                .startedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        Simulation savedSimulation = simulationRepository.save(simulation);

        try {
            SimulationResult result = monteCarloService.runSimulation(portfolio, parameters);
            result.setSimulation(savedSimulation);
            
            SimulationResult savedResult = simulationResultRepository.save(result);
            
            savedSimulation.setResult(savedResult);
            savedSimulation.setStatus(Simulation.SimulationStatus.COMPLETED);
            savedSimulation.setCompletedAt(LocalDateTime.now());
            
            return simulationRepository.save(savedSimulation);
        } catch (Exception e) {
            savedSimulation.setStatus(Simulation.SimulationStatus.FAILED);
            savedSimulation.setCompletedAt(LocalDateTime.now());
            simulationRepository.save(savedSimulation);
            throw new RuntimeException("Simulation failed: " + e.getMessage(), e);
        }
    }
}
