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
		return List.of(
				assessment.aggregatedRiskScore() > 10 ? 
						"High risk level detected. Consider risk mitigation strategies." : 
						"Risk level is acceptable.",
				assessment.criticalRisks().isEmpty() ? 
						"No critical risks identified." : 
						"Address " + assessment.criticalRisks().size() + " critical risk(s) immediately.",
				"Diversify portfolio to reduce concentration risk.",
				"Regular monitoring and rebalancing recommended."
		);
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
