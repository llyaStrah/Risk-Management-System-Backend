package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssessPortfolioRiskUseCase {
	private final PortfolioRepository portfolioRepository;
	private final RiskRepository riskRepository;

	@Transactional(readOnly = true)
	public PortfolioRiskAssessment execute(Long portfolioId) {
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

		List<Risk> risks = riskRepository.findByPortfolioId(portfolioId);

		Map<Risk.RiskType, List<Risk>> risksByType = risks.stream()
				.collect(Collectors.groupingBy(Risk::getType));

		Map<Risk.RiskLevel, Long> risksByLevel = risks.stream()
				.collect(Collectors.groupingBy(Risk::getLevel, Collectors.counting()));

		double aggregatedRiskScore = calculateAggregatedRiskScore(risks);
		List<Risk> criticalRisks = risks.stream()
				.filter(r -> r.getLevel() == Risk.RiskLevel.CRITICAL || r.getLevel() == Risk.RiskLevel.HIGH)
				.toList();

		Map<String, Double> riskMatrix = buildRiskMatrix(risks);

		return new PortfolioRiskAssessment(
				portfolio.getId(),
				portfolio.getName(),
				risks.size(),
				risksByType,
				risksByLevel,
				aggregatedRiskScore,
				criticalRisks,
				riskMatrix
		);
	}

	private double calculateAggregatedRiskScore(List<Risk> risks) {
		return risks.stream()
				.mapToDouble(r -> (r.getProbability() != null ? r.getProbability() : 0.0) *
						(r.getImpact() != null ? r.getImpact() : 0.0))
				.sum();
	}

	private Map<String, Double> buildRiskMatrix(List<Risk> risks) {
		Map<String, Double> matrix = new HashMap<>();
		for (Risk risk : risks) {
			String key = risk.getLevel() + "_" + risk.getType();
			double score = (risk.getProbability() != null ? risk.getProbability() : 0.0) *
					(risk.getImpact() != null ? risk.getImpact() : 0.0);
			matrix.put(key, matrix.getOrDefault(key, 0.0) + score);
		}
		return matrix;
	}

	public record PortfolioRiskAssessment(
			Long portfolioId,
			String portfolioName,
			int totalRisks,
			Map<Risk.RiskType, List<Risk>> risksByType,
			Map<Risk.RiskLevel, Long> risksByLevel,
			double aggregatedRiskScore,
			List<Risk> criticalRisks,
			Map<String, Double> riskMatrix
	) {}
}
