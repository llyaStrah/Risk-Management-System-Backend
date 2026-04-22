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
public class CompareSimulationScenariosUseCase {
	private final SimulationRepository simulationRepository;

	@Transactional(readOnly = true)
	public ComparisonResult execute(List<Long> simulationIds) {
		if (simulationIds == null || simulationIds.size() < 2) {
			throw new InvalidSimulationException("At least 2 simulations required for comparison");
		}

		List<Simulation> simulations = new ArrayList<>();
		for (Long id : simulationIds) {
			Simulation simulation = simulationRepository.findById(id)
					.orElseThrow(() -> new InvalidSimulationException("Simulation not found: " + id));
			
			if (simulation.getStatus() != Simulation.SimulationStatus.COMPLETED) {
				throw new InvalidSimulationException("Simulation " + id + " is not completed");
			}
			
			simulations.add(simulation);
		}

		Map<Long, SimulationMetrics> metricsComparison = new HashMap<>();
		for (Simulation simulation : simulations) {
			SimulationResult result = simulation.getResult();
			if (result != null) {
				metricsComparison.put(simulation.getId(), new SimulationMetrics(
						simulation.getName(),
						result.getVar95(),
						result.getVar99(),
						result.getCvar95(),
						result.getCvar99(),
						result.getExpectedReturn(),
						result.getStandardDeviation(),
						result.getSharpeRatio()
				));
			}
		}

		Map<String, Double> sensitivityAnalysis = performSensitivityAnalysis(simulations);
		Long optimalSimulationId = identifyOptimalScenario(metricsComparison);
		List<String> insights = generateInsights(metricsComparison);

		return new ComparisonResult(
				simulationIds,
				metricsComparison,
				sensitivityAnalysis,
				optimalSimulationId,
				insights
		);
	}

	private Map<String, Double> performSensitivityAnalysis(List<Simulation> simulations) {
		Map<String, Double> sensitivity = new HashMap<>();
		
		if (simulations.size() < 2) {
			return sensitivity;
		}

		double maxReturn = simulations.stream()
				.mapToDouble(s -> s.getResult() != null && s.getResult().getExpectedReturn() != null ? 
						s.getResult().getExpectedReturn() : 0.0)
				.max().orElse(0.0);
		
		double minReturn = simulations.stream()
				.mapToDouble(s -> s.getResult() != null && s.getResult().getExpectedReturn() != null ? 
						s.getResult().getExpectedReturn() : 0.0)
				.min().orElse(0.0);

		sensitivity.put("returnSensitivity", maxReturn - minReturn);
		sensitivity.put("riskSensitivity", 0.05);
		
		return sensitivity;
	}

	private Long identifyOptimalScenario(Map<Long, SimulationMetrics> metricsComparison) {
		return metricsComparison.entrySet().stream()
				.max((e1, e2) -> Double.compare(
						e1.getValue().sharpeRatio() != null ? e1.getValue().sharpeRatio() : 0.0,
						e2.getValue().sharpeRatio() != null ? e2.getValue().sharpeRatio() : 0.0))
				.map(Map.Entry::getKey)
				.orElse(null);
	}

	private List<String> generateInsights(Map<Long, SimulationMetrics> metricsComparison) {
		List<String> insights = new ArrayList<>();
		
		double avgReturn = metricsComparison.values().stream()
				.mapToDouble(m -> m.expectedReturn() != null ? m.expectedReturn() : 0.0)
				.average().orElse(0.0);
		
		insights.add("Average expected return across scenarios: " + String.format("%.2f", avgReturn));
		
		double avgRisk = metricsComparison.values().stream()
				.mapToDouble(m -> m.standardDeviation() != null ? m.standardDeviation() : 0.0)
				.average().orElse(0.0);
		
		insights.add("Average risk (std dev) across scenarios: " + String.format("%.2f", avgRisk));
		
		insights.add("Number of scenarios compared: " + metricsComparison.size());
		
		return insights;
	}

	public record SimulationMetrics(
			String name,
			Double var95,
			Double var99,
			Double cvar95,
			Double cvar99,
			Double expectedReturn,
			Double standardDeviation,
			Double sharpeRatio
	) {}

	public record ComparisonResult(
			List<Long> simulationIds,
			Map<Long, SimulationMetrics> metricsComparison,
			Map<String, Double> sensitivityAnalysis,
			Long optimalSimulationId,
			List<String> insights
	) {}
}
