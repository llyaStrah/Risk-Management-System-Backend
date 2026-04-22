package com.coursework.riskmanagement.application.service;

import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.SimulationResult;
import com.coursework.riskmanagement.domain.valueobject.MonteCarloParameters;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MonteCarloSimulationServiceTest {

    @InjectMocks
    private MonteCarloSimulationService simulationService;

    @Test
    void testRunSimulation() {
        Portfolio portfolio = Portfolio.builder()
                .id(1L)
                .name("Test Portfolio")
                .totalValue(100000.0)
                .build();

        MonteCarloParameters parameters = new MonteCarloParameters(
                10000,
                30,
                0.95,
                "NORMAL"
        );

        SimulationResult result = simulationService.runSimulation(portfolio, parameters);

        assertNotNull(result);
        assertNotNull(result.getVar95());
        assertNotNull(result.getVar99());
        assertNotNull(result.getCvar95());
        assertNotNull(result.getCvar99());
        assertNotNull(result.getExpectedReturn());
        assertNotNull(result.getStandardDeviation());
        assertNotNull(result.getSharpeRatio());
        assertTrue(result.getStandardDeviation() >= 0);
        assertNotNull(result.getResultData());
    }
}
