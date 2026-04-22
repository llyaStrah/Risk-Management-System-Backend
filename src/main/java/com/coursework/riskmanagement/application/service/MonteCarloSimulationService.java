package com.coursework.riskmanagement.application.service;

import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.SimulationResult;
import com.coursework.riskmanagement.domain.valueobject.MonteCarloParameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.distribution.NormalDistribution;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.IntStream;

@Service
@Slf4j
public class MonteCarloSimulationService {

    public SimulationResult runSimulation(Portfolio portfolio, MonteCarloParameters parameters) {
        log.info("Starting Monte Carlo simulation for portfolio: {}", portfolio.getName());
        log.info("Portfolio total value: {}", portfolio.getTotalValue());

        int iterations = parameters.iterations();
        int timeHorizon = parameters.timeHorizon();
        double confidenceLevel = parameters.confidenceLevel();
        
        log.info("Simulation parameters - iterations: {}, timeHorizon: {}, confidenceLevel: {}", 
                iterations, timeHorizon, confidenceLevel);

        // Generate random returns using normal distribution
        NormalDistribution distribution = new NormalDistribution(0.05, 0.15); // mean=5%, std=15%
        
        double[] portfolioReturns = IntStream.range(0, iterations)
                .mapToDouble(i -> generatePortfolioReturn(distribution, timeHorizon))
                .toArray();
        
        log.info("Generated {} portfolio returns", portfolioReturns.length);
        log.info("Sample returns (first 5): {}", Arrays.toString(Arrays.copyOf(portfolioReturns, Math.min(5, portfolioReturns.length))));

        // Calculate statistics
        DescriptiveStatistics stats = new DescriptiveStatistics(portfolioReturns);
        
        double expectedReturn = stats.getMean();
        double standardDeviation = stats.getStandardDeviation();
        
        log.info("Expected return: {}, Standard deviation: {}", expectedReturn, standardDeviation);
        
        // Save copy for max drawdown calculation before sorting
        double[] unsortedReturns = Arrays.copyOf(portfolioReturns, portfolioReturns.length);
        
        // Calculate VaR and CVaR
        Arrays.sort(portfolioReturns);
        log.info("Sorted returns (first 5): {}", Arrays.toString(Arrays.copyOf(portfolioReturns, Math.min(5, portfolioReturns.length))));
        log.info("Sorted returns (last 5): {}", Arrays.toString(Arrays.copyOfRange(portfolioReturns, 
                Math.max(0, portfolioReturns.length - 5), portfolioReturns.length)));
        
        int var95Index = Math.max(0, (int) ((1 - 0.95) * iterations) - 1);
        int var99Index = Math.max(0, (int) ((1 - 0.99) * iterations) - 1);
        
        log.info("VaR indices - 95%: {}, 99%: {}", var95Index, var99Index);
        log.info("Returns at VaR indices - 95%: {}, 99%: {}", portfolioReturns[var95Index], portfolioReturns[var99Index]);
        
        double portfolioValue = (portfolio.getTotalValue() != null && portfolio.getTotalValue() > 0) 
                ? portfolio.getTotalValue() 
                : 100000.0;
        log.info("Using portfolio value: {} (original: {})", portfolioValue, portfolio.getTotalValue());
        
        double var95 = -portfolioReturns[var95Index] * portfolioValue;
        double var99 = -portfolioReturns[var99Index] * portfolioValue;
        
        log.info("Calculated VaR - 95%: {}, 99%: {}", var95, var99);
        
        // CVaR (Expected Shortfall) - average of losses worse than VaR
        double cvar95 = var95Index > 0 ? -Arrays.stream(portfolioReturns, 0, var95Index + 1).average().orElse(0) * portfolioValue : 0;
        double cvar99 = var99Index > 0 ? -Arrays.stream(portfolioReturns, 0, var99Index + 1).average().orElse(0) * portfolioValue : 0;
        
        log.info("Calculated CVaR - 95%: {}, 99%: {}", cvar95, cvar99);
        
        // Sharpe Ratio (assuming risk-free rate of 2%)
        double riskFreeRate = 0.02;
        double sharpeRatio = (expectedReturn - riskFreeRate) / standardDeviation;
        
        // Max Drawdown - use unsorted returns for cumulative path
        double maxDrawdown = calculateMaxDrawdown(unsortedReturns) * portfolioValue;
        
        log.info("Calculated Max Drawdown: {}", maxDrawdown);

        Map<String, Object> resultData = new HashMap<>();
        resultData.put("iterations", iterations);
        resultData.put("timeHorizon", timeHorizon);
        resultData.put("confidenceLevel", confidenceLevel);
        resultData.put("distributionType", parameters.distributionType());
        
        SimulationResult result = SimulationResult.builder()
                .var95(var95)
                .var99(var99)
                .cvar95(cvar95)
                .cvar99(cvar99)
                .expectedReturn(expectedReturn * 100) // Convert to percentage
                .standardDeviation(standardDeviation * 100)
                .sharpeRatio(sharpeRatio)
                .maxDrawdown(maxDrawdown)
                .resultData(resultData)
                .build();
        
        log.info("Final result - VaR95: {}, VaR99: {}, CVaR95: {}, CVaR99: {}, MaxDrawdown: {}",
                result.getVar95(), result.getVar99(), result.getCvar95(), result.getCvar99(), result.getMaxDrawdown());

        return result;
    }

    private double generatePortfolioReturn(NormalDistribution distribution, int timeHorizon) {
        double cumulativeReturn = 0.0;
        for (int day = 0; day < timeHorizon; day++) {
            cumulativeReturn += distribution.sample();
        }
        return cumulativeReturn / timeHorizon;
    }

    private double calculateMaxDrawdown(double[] returns) {
        double maxDrawdown = 0.0;
        double peak = Double.NEGATIVE_INFINITY;
        
        for (double value : returns) {
            if (value > peak) {
                peak = value;
            }
            double drawdown = peak - value;
            if (drawdown > maxDrawdown) {
                maxDrawdown = drawdown;
            }
        }
        
        log.debug("Max drawdown calculation - peak: {}, maxDrawdown: {}", peak, maxDrawdown);
        
        return maxDrawdown;
    }
}
