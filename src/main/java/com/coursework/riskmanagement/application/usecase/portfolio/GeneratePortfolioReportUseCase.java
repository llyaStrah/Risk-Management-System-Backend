package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.application.usecase.analytics.GenerateInvestmentRecommendationsUseCase;
import com.coursework.riskmanagement.application.usecase.analytics.PredictMarketTrendsUseCase;
import com.coursework.riskmanagement.application.usecase.risk.AssessPortfolioRiskUseCase;
import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class GeneratePortfolioReportUseCase {
	private final PortfolioRepository portfolioRepository;
	private final AnalyzePortfolioPerformanceUseCase analyzePortfolioPerformanceUseCase;
	private final CalculatePortfolioDiversificationUseCase calculatePortfolioDiversificationUseCase;
	private final AssessPortfolioRiskUseCase assessPortfolioRiskUseCase;
	private final PredictMarketTrendsUseCase predictMarketTrendsUseCase;
	private final GenerateInvestmentRecommendationsUseCase generateInvestmentRecommendationsUseCase;

	@Transactional(readOnly = true)
	public ComprehensivePortfolioReport execute(Long portfolioId, ReportFormat format) {
		Portfolio portfolio = portfolioRepository.findById(portfolioId)
				.orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

		// Gather all analytics
		LocalDateTime startDate = LocalDateTime.now().minusMonths(1);
		LocalDateTime endDate = LocalDateTime.now();
		
		AnalyzePortfolioPerformanceUseCase.PerformanceAnalysis performance = 
				analyzePortfolioPerformanceUseCase.execute(portfolioId, startDate, endDate);
		
		CalculatePortfolioDiversificationUseCase.DiversificationAnalysis diversification = 
				calculatePortfolioDiversificationUseCase.execute(portfolioId);
		
		AssessPortfolioRiskUseCase.PortfolioRiskAssessment riskAssessment = 
				assessPortfolioRiskUseCase.execute(portfolioId);
		
		PredictMarketTrendsUseCase.TrendPrediction marketTrends = 
				predictMarketTrendsUseCase.execute(portfolioId, 30);
		
		GenerateInvestmentRecommendationsUseCase.InvestmentRecommendations recommendations = 
				generateInvestmentRecommendationsUseCase.execute(portfolioId, 
						GenerateInvestmentRecommendationsUseCase.RiskProfile.MODERATE);

		return new ComprehensivePortfolioReport(
				portfolio.getId(),
				portfolio.getName(),
				LocalDateTime.now(),
				format,
				performance,
				diversification,
				riskAssessment,
				marketTrends,
				recommendations
		);
	}

	public enum ReportFormat {
		PDF, EXCEL, JSON, HTML
	}

	public record ComprehensivePortfolioReport(
			Long portfolioId,
			String portfolioName,
			LocalDateTime generatedAt,
			ReportFormat format,
			AnalyzePortfolioPerformanceUseCase.PerformanceAnalysis performance,
			CalculatePortfolioDiversificationUseCase.DiversificationAnalysis diversification,
			AssessPortfolioRiskUseCase.PortfolioRiskAssessment riskAssessment,
			PredictMarketTrendsUseCase.TrendPrediction marketTrends,
			GenerateInvestmentRecommendationsUseCase.InvestmentRecommendations recommendations
	) {}
}
