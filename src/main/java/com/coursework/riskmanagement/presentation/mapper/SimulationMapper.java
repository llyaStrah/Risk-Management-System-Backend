package com.coursework.riskmanagement.presentation.mapper;

import com.coursework.riskmanagement.application.dto.response.SimulationResponse;
import com.coursework.riskmanagement.application.dto.response.SimulationResultResponse;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.model.SimulationResult;
import org.springframework.stereotype.Component;

@Component
public class SimulationMapper {

    public SimulationResponse toResponse(Simulation simulation) {
        if (simulation == null) return null;
        
        return new SimulationResponse(
                simulation.getId(),
                simulation.getName(),
                simulation.getType() != null ? simulation.getType().name() : null,
                simulation.getPortfolio() != null ? simulation.getPortfolio().getId() : null,
                simulation.getStatus() != null ? simulation.getStatus().name() : null,
                simulation.getParameters() != null ? simulation.getParameters().iterations() : null,
                simulation.getParameters() != null ? simulation.getParameters().timeHorizon() : null,
                simulation.getParameters() != null ? simulation.getParameters().confidenceLevel() : null,
                simulation.getStartedAt(),
                simulation.getCompletedAt(),
                simulation.getCreatedAt(),
                toResultResponse(simulation.getResult())
        );
    }

    private SimulationResultResponse toResultResponse(SimulationResult result) {
        if (result == null) return null;
        
        return new SimulationResultResponse(
                result.getId(),
                result.getVar95(),
                result.getVar99(),
                result.getCvar95(),
                result.getCvar99(),
                result.getExpectedReturn(),
                result.getStandardDeviation(),
                result.getSharpeRatio(),
                result.getMaxDrawdown(),
                result.getResultData()
        );
    }
}
