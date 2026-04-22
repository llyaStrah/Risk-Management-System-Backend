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
        // Annual return: 8%, Annual volatility: 15%
        // Convert to daily: daily_return = annual / 252, daily_vol = annual / sqrt(252)
        double annualReturn = 0.08;
        double annualVolatility = 0.15;
        double dailyReturn = annualReturn / 252.0;
        double dailyVolatility = annualVolatility / Math.sqrt(252.0);
        
        NormalDistribution distribution = new NormalDistribution(dailyReturn, dailyVolatility);
        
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
        
        int var95Index = (int) ((1 - 0.95) * iterations);
        int var99Index = (int) ((1 - 0.99) * iterations);
        
        log.info("VaR indices - 95%: {}, 99%: {}", var95Index, var99Index);
        log.info("Returns at VaR indices - 95%: {}, 99%: {}", portfolioReturns[var95Index], portfolioReturns[var99Index]);
        
        double portfolioValue = (portfolio.getTotalValue() != null && portfolio.getTotalValue() > 0) 
                ? portfolio.getTotalValue() 
                : 100000.0;
        log.info("Using portfolio value: {} (original: {})", portfolioValue, portfolio.getTotalValue());
        
        // VaR is the loss at the confidence level (negative return * portfolio value)
        double var95 = Math.abs(portfolioReturns[var95Index]) * portfolioValue;
        double var99 = Math.abs(portfolioReturns[var99Index]) * portfolioValue;
        
        log.info("Calculated VaR - 95%: {}, 99%: {}", var95, var99);
        
        // CVaR (Expected Shortfall) - average of losses worse than VaR
        double cvar95 = var95Index > 0 ? Math.abs(Arrays.stream(portfolioReturns, 0, var95Index + 1).average().orElse(0)) * portfolioValue : var95;
        double cvar99 = var99Index > 0 ? Math.abs(Arrays.stream(portfolioReturns, 0, var99Index + 1).average().orElse(0)) * portfolioValue : var99;
        
        log.info("Calculated CVaR - 95%: {}, 99%: {}", cvar95, cvar99);
        
        // Sharpe Ratio (assuming risk-free rate of 2%)
        double riskFreeRate = 0.02 / 252.0 * timeHorizon; // Convert annual to period rate
        double sharpeRatio = standardDeviation > 0 ? (expectedReturn - riskFreeRate) / standardDeviation : 0;
        
        // Max Drawdown - calculate for each simulation path and take the average
        double maxDrawdown = calculateAverageMaxDrawdown(iterations, timeHorizon, distribution) * portfolioValue;
        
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
        // Simulate daily returns and compound them
        double cumulativeReturn = 1.0;
        for (int day = 0; day < timeHorizon; day++) {
            double dailyReturn = distribution.sample();
            cumulativeReturn *= (1 + dailyReturn);
        }
        // Return the total return over the period
        return cumulativeReturn - 1.0;
    }

    private double calculateAverageMaxDrawdown(int iterations, int timeHorizon, NormalDistribution distribution) {
        double totalMaxDrawdown = 0.0;
        int sampleSize = Math.min(1000, iterations); // Sample 1000 paths for efficiency
        
        for (int i = 0; i < sampleSize; i++) {
            double[] path = new double[timeHorizon];
            for (int day = 0; day < timeHorizon; day++) {
                path[day] = distribution.sample();
            }
            totalMaxDrawdown += calculateMaxDrawdown(path);
        }
        
        return totalMaxDrawdown / sampleSize;
    }

    private double calculateMaxDrawdown(double[] returns) {
        double maxDrawdown = 0.0;
        double cumulativeReturn = 0.0;
        double peak = 0.0;
        
        for (double dailyReturn : returns) {
            cumulativeReturn += dailyReturn;
            if (cumulativeReturn > peak) {
                peak = cumulativeReturn;
            }
            double drawdown = peak - cumulativeReturn;
            if (drawdown > maxDrawdown) {
                maxDrawdown = drawdown;
            }
        }
        
        return maxDrawdown;
    }
}
