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
    void testRunSimulation_ShouldReturnValidResult() {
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

    @Test
    void testRunSimulation_VaRShouldBePositive() {
        Portfolio portfolio = Portfolio.builder()
                .id(1L)
                .name("Test Portfolio")
                .totalValue(10000.0)
                .build();

        MonteCarloParameters parameters = new MonteCarloParameters(
                1000,
                30,
                0.95,
                "NORMAL"
        );

        SimulationResult result = simulationService.runSimulation(portfolio, parameters);

        assertTrue(result.getVar95() > 0, "VaR 95% should be positive");
        assertTrue(result.getVar99() > 0, "VaR 99% should be positive");
    }

    @Test
    void testRunSimulation_CVaRShouldBeGreaterThanVaR() {
        Portfolio portfolio = Portfolio.builder()
                .id(1L)
                .name("Test Portfolio")
                .totalValue(10000.0)
                .build();

        MonteCarloParameters parameters = new MonteCarloParameters(
                1000,
                30,
                0.95,
                "NORMAL"
        );

        SimulationResult result = simulationService.runSimulation(portfolio, parameters);

        assertTrue(result.getCvar95() >= result.getVar95(), "CVaR 95% should be >= VaR 95%");
        assertTrue(result.getCvar99() >= result.getVar99(), "CVaR 99% should be >= VaR 99%");
    }

    @Test
    void testRunSimulation_VaR99ShouldBeGreaterThanVaR95() {
        Portfolio portfolio = Portfolio.builder()
                .id(1L)
                .name("Test Portfolio")
                .totalValue(10000.0)
                .build();

        MonteCarloParameters parameters = new MonteCarloParameters(
                1000,
                30,
                0.95,
                "NORMAL"
        );

        SimulationResult result = simulationService.runSimulation(portfolio, parameters);

        assertTrue(result.getVar99() > result.getVar95(), "VaR 99% should be > VaR 95%");
    }

    @Test
    void testRunSimulation_MaxDrawdownShouldBeReasonable() {
        Portfolio portfolio = Portfolio.builder()
                .id(1L)
                .name("Test Portfolio")
                .totalValue(10000.0)
                .build();

        MonteCarloParameters parameters = new MonteCarloParameters(
                1000,
                30,
                0.95,
                "NORMAL"
        );

        SimulationResult result = simulationService.runSimulation(portfolio, parameters);

        assertTrue(result.getMaxDrawdown() > 0, "Max drawdown should be positive");
        assertTrue(result.getMaxDrawdown() < portfolio.getTotalValue(), 
                "Max drawdown should be less than portfolio value");
    }
}
