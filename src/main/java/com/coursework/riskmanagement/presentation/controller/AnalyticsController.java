package com.coursework.riskmanagement.presentation.controller;

import com.coursework.riskmanagement.application.usecase.analytics.GenerateInvestmentRecommendationsUseCase;
import com.coursework.riskmanagement.application.usecase.analytics.PredictMarketTrendsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

	private final PredictMarketTrendsUseCase predictMarketTrendsUseCase;
	private final GenerateInvestmentRecommendationsUseCase generateInvestmentRecommendationsUseCase;

	@GetMapping("/portfolio/{id}/trends")
	@PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
	public ResponseEntity<PredictMarketTrendsUseCase.TrendPrediction> predictTrends(
			@PathVariable Long id,
			@RequestParam(defaultValue = "30") int forecastHorizonDays) {
		PredictMarketTrendsUseCase.TrendPrediction prediction = 
				predictMarketTrendsUseCase.execute(id, forecastHorizonDays);
		return ResponseEntity.ok(prediction);
	}

	@PostMapping("/portfolio/{id}/recommendations")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<GenerateInvestmentRecommendationsUseCase.InvestmentRecommendations> 
			generateRecommendations(
			@PathVariable Long id,
			@RequestParam(defaultValue = "MODERATE") 
			GenerateInvestmentRecommendationsUseCase.RiskProfile riskProfile) {
		GenerateInvestmentRecommendationsUseCase.InvestmentRecommendations recommendations = 
				generateInvestmentRecommendationsUseCase.execute(id, riskProfile);
		return ResponseEntity.ok(recommendations);
	}
}
