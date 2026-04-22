package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.domain.exception.InvalidSimulationException;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.model.SimulationResult;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyzeSimulationResultsUseCase {
	private final SimulationRepository simulationRepository;

	@Transactional(readOnly = true)
	public ResultAnalysis execute(Long simulationId) {
		Simulation simulation = simulationRepository.findById(simulationId)
				.orElseThrow(() -> new InvalidSimulationException("Simulation not found"));

		if (simulation.getStatus() != Simulation.SimulationStatus.COMPLETED) {
			throw new InvalidSimulationException("Simulation is not completed");
		}

		SimulationResult result = simulation.getResult();
		if (result == null) {
			throw new InvalidSimulationException("Simulation has no results");
		}

		StatisticalSummary statistics = calculateStatistics(result);
		List<ExtremeScenario> extremeScenarios = identifyExtremeScenarios(result);
		Map<String, Double> quantiles = calculateQuantiles(result);
		Map<String, Double> percentiles = calculatePercentiles(result);
		TailRiskAnalysis tailRisk = analyzeTailRisk(result);

		return new ResultAnalysis(
				simulation.getId(),
				simulation.getName(),
				statistics,
				extremeScenarios,
				quantiles,
				percentiles,
				tailRisk
		);
	}

	private StatisticalSummary calculateStatistics(SimulationResult result) {
		double mean = result.getExpectedReturn() != null ? result.getExpectedReturn() : 0.0;
		double stdDev = result.getStandardDeviation() != null ? result.getStandardDeviation() : 0.0;
		double variance = stdDev * stdDev;
		double skewness = 0.0;
		double kurtosis = 3.0;
		double median = mean;

		return new StatisticalSummary(mean, median, stdDev, variance, skewness, kurtosis);
	}

	private List<ExtremeScenario> identifyExtremeScenarios(SimulationResult result) {
		List<ExtremeScenario> scenarios = new ArrayList<>();
		
		double worstCase = result.getVar99() != null ? result.getVar99() : 0.0;
		scenarios.add(new ExtremeScenario("Worst Case (99% VaR)", worstCase, 0.01));
		
		double bestCase = result.getExpectedReturn() != null ? 
				result.getExpectedReturn() * 2 : 0.0;
		scenarios.add(new ExtremeScenario("Best Case", bestCase, 0.01));
		
		double moderateCase = result.getExpectedReturn() != null ? result.getExpectedReturn() : 0.0;
		scenarios.add(new ExtremeScenario("Expected Case", moderateCase, 0.50));
		
		return scenarios;
	}

	private Map<String, Double> calculateQuantiles(SimulationResult result) {
		Map<String, Double> quantiles = new HashMap<>();
		double mean = result.getExpectedReturn() != null ? result.getExpectedReturn() : 0.0;
		double stdDev = result.getStandardDeviation() != null ? result.getStandardDeviation() : 0.0;
		
		quantiles.put("Q1 (25%)", mean - 0.675 * stdDev);
		quantiles.put("Q2 (50%)", mean);
		quantiles.put("Q3 (75%)", mean + 0.675 * stdDev);
		
		return quantiles;
	}

	private Map<String, Double> calculatePercentiles(SimulationResult result) {
		Map<String, Double> percentiles = new HashMap<>();
		double mean = result.getExpectedReturn() != null ? result.getExpectedReturn() : 0.0;
		double stdDev = result.getStandardDeviation() != null ? result.getStandardDeviation() : 0.0;
		
		percentiles.put("P5", mean - 1.645 * stdDev);
		percentiles.put("P10", mean - 1.282 * stdDev);
		percentiles.put("P50", mean);
		percentiles.put("P90", mean + 1.282 * stdDev);
		percentiles.put("P95", mean + 1.645 * stdDev);
		
		return percentiles;
	}

	private TailRiskAnalysis analyzeTailRisk(SimulationResult result) {
		double leftTailRisk = result.getCvar95() != null ? Math.abs(result.getCvar95()) : 0.0;
		double rightTailRisk = result.getExpectedReturn() != null ? 
				result.getExpectedReturn() * 1.5 : 0.0;
		double tailRatio = rightTailRisk > 0 ? leftTailRisk / rightTailRisk : 0.0;
		
		String assessment = tailRatio > 0.5 ? "High tail risk" : 
				tailRatio > 0.3 ? "Moderate tail risk" : "Low tail risk";
		
		return new TailRiskAnalysis(leftTailRisk, rightTailRisk, tailRatio, assessment);
	}

	public record StatisticalSummary(
			double mean,
			double median,
			double standardDeviation,
			double variance,
			double skewness,
			double kurtosis
	) {}

	public record ExtremeScenario(
			String name,
			double value,
			double probability
	) {}

	public record TailRiskAnalysis(
			double leftTailRisk,
			double rightTailRisk,
			double tailRatio,
			String assessment
	) {}

	public record ResultAnalysis(
			Long simulationId,
			String simulationName,
			StatisticalSummary statistics,
			List<ExtremeScenario> extremeScenarios,
			Map<String, Double> quantiles,
			Map<String, Double> percentiles,
			TailRiskAnalysis tailRisk
	) {}
}
