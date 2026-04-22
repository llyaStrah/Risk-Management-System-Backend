package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GenerateRiskReportUseCase {
	private final PortfolioRepository portfolioRepository;
	private final RiskRepository riskRepository;
	private final AssessPortfolioRiskUseCase assessPortfolioRiskUseCase;

	@Transactional(readOnly = true)
	public RiskReport execute(Long portfolioId, ReportFormat format) {
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

		List<Risk> risks = riskRepository.findByPortfolioId(portfolioId);
		AssessPortfolioRiskUseCase.PortfolioRiskAssessment assessment = 
				assessPortfolioRiskUseCase.execute(portfolioId);

		Map<Risk.RiskType, Double> riskDistribution = risks.stream()
				.collect(Collectors.groupingBy(
						Risk::getType,
						Collectors.summingDouble(r -> 
								(r.getProbability() != null ? r.getProbability() : 0.0) * 
								(r.getImpact() != null ? r.getImpact() : 0.0))
				));

		List<String> recommendations = generateRecommendations(assessment);
		String historicalAnalysis = analyzeHistoricalTrends(risks);

		return new RiskReport(
				portfolio.getId(),
				portfolio.getName(),
				LocalDateTime.now(),
				format,
				assessment,
				riskDistribution,
				recommendations,
				historicalAnalysis
		);
	}

	private List<String> generateRecommendations(AssessPortfolioRiskUseCase.PortfolioRiskAssessment assessment) {
		List<String> recommendations = new ArrayList<>();
		
		// Aggregated risk score recommendations
		if (assessment.aggregatedRiskScore() > 1000) {
			recommendations.add(String.format(
					"Critical risk level detected (score: %.0f). Immediate action required to mitigate high-impact risks.",
					assessment.aggregatedRiskScore()));
		} else if (assessment.aggregatedRiskScore() > 500) {
			recommendations.add(String.format(
					"High risk level detected (score: %.0f). Consider implementing risk mitigation strategies.",
					assessment.aggregatedRiskScore()));
		} else if (assessment.aggregatedRiskScore() > 100) {
			recommendations.add(String.format(
					"Moderate risk level (score: %.0f). Monitor risks and maintain current mitigation measures.",
					assessment.aggregatedRiskScore()));
		} else {
			recommendations.add(String.format(
					"Low risk level (score: %.0f). Portfolio risk is well-managed.",
					assessment.aggregatedRiskScore()));
		}
		
		// Critical risks recommendations
		if (!assessment.criticalRisks().isEmpty()) {
			long criticalCount = assessment.criticalRisks().stream()
					.filter(r -> r.getLevel() == Risk.RiskLevel.CRITICAL)
					.count();
			long highCount = assessment.criticalRisks().size() - criticalCount;
			
			if (criticalCount > 0 && highCount > 0) {
				recommendations.add(String.format(
						"Address %d CRITICAL and %d HIGH risk(s) immediately. Review mitigation plans for each.",
						criticalCount, highCount));
			} else if (criticalCount > 0) {
				recommendations.add(String.format(
						"Address %d CRITICAL risk(s) immediately. These pose severe threats to portfolio.",
						criticalCount));
			} else {
				recommendations.add(String.format(
						"Address %d HIGH risk(s) promptly. Develop mitigation strategies to prevent escalation.",
						highCount));
			}
		} else {
			recommendations.add("No critical or high-severity risks identified. Continue regular monitoring.");
		}
		
		// Risk type distribution recommendations
		Map<Risk.RiskType, Long> typeCount = assessment.risksByType().entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> (long) e.getValue().size()));
		
		Risk.RiskType dominantType = typeCount.entrySet().stream()
				.max(Map.Entry.comparingByValue())
				.map(Map.Entry::getKey)
				.orElse(null);
		
		if (dominantType != null && typeCount.get(dominantType) > assessment.totalRisks() / 2) {
			recommendations.add(String.format(
					"High concentration of %s risks (%d out of %d). Diversify risk management focus across other risk types.",
					dominantType, typeCount.get(dominantType), assessment.totalRisks()));
		}
		
		// General recommendations based on total risk count
		if (assessment.totalRisks() == 0) {
			recommendations.add("No risks identified. Consider conducting comprehensive risk assessment.");
		} else if (assessment.totalRisks() < 5) {
			recommendations.add(String.format(
					"Limited risk coverage (%d risks tracked). Expand risk identification to cover all risk categories.",
					assessment.totalRisks()));
		}
		
		recommendations.add("Implement regular risk monitoring and quarterly portfolio rebalancing.");
		
		return recommendations;
	}

	private String analyzeHistoricalTrends(List<Risk> risks) {
		long recentRisks = risks.stream()
				.filter(r -> r.getIdentifiedAt().isAfter(LocalDateTime.now().minusDays(30)))
				.count();
		return "Recent risk trend: " + recentRisks + " new risks identified in the last 30 days.";
	}

	public enum ReportFormat {
		PDF, EXCEL, JSON, HTML
	}

	public record RiskReport(
			Long portfolioId,
			String portfolioName,
			LocalDateTime generatedAt,
			ReportFormat format,
			AssessPortfolioRiskUseCase.PortfolioRiskAssessment assessment,
			Map<Risk.RiskType, Double> riskDistribution,
			List<String> recommendations,
			String historicalAnalysis
	) {}
}
