package com.coursework.riskmanagement.infrastructure.report;

import com.coursework.riskmanagement.application.usecase.analytics.GenerateInvestmentRecommendationsUseCase;
import com.coursework.riskmanagement.application.usecase.analytics.PredictMarketTrendsUseCase;
import com.coursework.riskmanagement.application.usecase.portfolio.AnalyzePortfolioPerformanceUseCase;
import com.coursework.riskmanagement.application.usecase.portfolio.CalculatePortfolioDiversificationUseCase;
import com.coursework.riskmanagement.application.usecase.portfolio.GeneratePortfolioReportUseCase;
import com.coursework.riskmanagement.application.usecase.risk.AssessPortfolioRiskUseCase;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Risk;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
@Slf4j
public class ComprehensivePdfReportGenerator {
	
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
	
	public byte[] generatePortfolioReport(GeneratePortfolioReportUseCase.ComprehensivePortfolioReport report) {
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			PdfWriter writer = new PdfWriter(baos);
			PdfDocument pdf = new PdfDocument(writer);
			Document document = new Document(pdf);
			
			// Title
			addTitle(document, "COMPREHENSIVE PORTFOLIO REPORT");
			document.add(new Paragraph("Portfolio: " + report.portfolioName()).setFontSize(14).setBold());
			document.add(new Paragraph("Generated: " + report.generatedAt().format(DATE_FORMATTER)).setFontSize(10));
			document.add(new Paragraph("\n"));
			
			// 1. Performance Analysis
			addPerformanceSection(document, report.performance());
			
			// 2. Diversification Analysis
			addDiversificationSection(document, report.diversification());
			
			// 3. Risk Assessment
			addRiskSection(document, report.riskAssessment());
			
			// 4. Market Trends
			addMarketTrendsSection(document, report.marketTrends());
			
			// 5. Investment Recommendations
			addRecommendationsSection(document, report.recommendations());
			
			// Footer
			document.add(new Paragraph("\n\n"));
			document.add(new Paragraph("--- End of Report ---")
					.setTextAlignment(TextAlignment.CENTER)
					.setFontSize(10)
					.setItalic());
			
			document.close();
			
			log.info("Comprehensive PDF report generated for portfolio {}", report.portfolioId());
			return baos.toByteArray();
			
		} catch (Exception e) {
			log.error("Error generating comprehensive PDF report: {}", e.getMessage(), e);
			throw new RuntimeException("Failed to generate comprehensive PDF report", e);
		}
	}
	
	private void addTitle(Document document, String title) {
		Paragraph titlePara = new Paragraph(title)
				.setFontSize(20)
				.setBold()
				.setTextAlignment(TextAlignment.CENTER);
		document.add(titlePara);
	}
	
	private void addSectionTitle(Document document, String title) {
		document.add(new Paragraph(title).setFontSize(16).setBold().setMarginTop(10));
	}
	
	private void addPerformanceSection(Document document, AnalyzePortfolioPerformanceUseCase.PerformanceAnalysis performance) {
		addSectionTitle(document, "1. PERFORMANCE ANALYSIS");
		
		Table table = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1, 1}));
		table.setWidth(UnitValue.createPercentValue(100));
		
		table.addHeaderCell(createHeaderCell("Current Value"));
		table.addHeaderCell(createHeaderCell("Absolute Return"));
		table.addHeaderCell(createHeaderCell("Relative Return"));
		table.addHeaderCell(createHeaderCell("Benchmark"));
		
		table.addCell(String.format("$%.2f", performance.currentValue()));
		table.addCell(String.format("$%.2f", performance.absoluteReturn()));
		table.addCell(String.format("%.2f%%", performance.relativeReturn() * 100));
		table.addCell(String.format("%.2f%%", performance.benchmarkReturn() * 100));
		
		document.add(table);
		document.add(new Paragraph("\n"));
		
		// Risk Metrics
		Table riskTable = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1, 1}));
		riskTable.setWidth(UnitValue.createPercentValue(100));
		
		riskTable.addHeaderCell(createHeaderCell("Volatility"));
		riskTable.addHeaderCell(createHeaderCell("Sharpe Ratio"));
		riskTable.addHeaderCell(createHeaderCell("Alpha"));
		riskTable.addHeaderCell(createHeaderCell("Beta"));
		
		riskTable.addCell(String.format("%.2f%%", performance.volatility() * 100));
		riskTable.addCell(String.format("%.4f", performance.sharpeRatio()));
		riskTable.addCell(String.format("%.2f%%", performance.alpha() * 100));
		riskTable.addCell(String.format("%.4f", performance.beta()));
		
		document.add(riskTable);
		document.add(new Paragraph("\n"));
		
		// Asset Contributions
		if (!performance.assetContributions().isEmpty()) {
			document.add(new Paragraph("Asset Contributions:").setBold());
			for (Map.Entry<String, Double> entry : performance.assetContributions().entrySet()) {
				document.add(new Paragraph(String.format("  • %s: %.2f%%", entry.getKey(), entry.getValue())));
			}
			document.add(new Paragraph("\n"));
		}
	}
	
	private void addDiversificationSection(Document document, CalculatePortfolioDiversificationUseCase.DiversificationAnalysis diversification) {
		addSectionTitle(document, "2. DIVERSIFICATION ANALYSIS");
		
		Table table = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1}));
		table.setWidth(UnitValue.createPercentValue(100));
		
		table.addHeaderCell(createHeaderCell("Assets"));
		table.addHeaderCell(createHeaderCell("Herfindahl Index"));
		table.addHeaderCell(createHeaderCell("Effectiveness"));
		
		table.addCell(String.valueOf(diversification.numberOfAssets()));
		table.addCell(String.format("%.4f", diversification.herfindahlIndex()));
		table.addCell(String.format("%.1f%%", diversification.diversificationEffectiveness() * 100));
		
		document.add(table);
		document.add(new Paragraph("\n"));
		
		// Concentration by Type
		if (!diversification.concentrationByType().isEmpty()) {
			document.add(new Paragraph("Concentration by Asset Type:").setBold());
			for (Map.Entry<Asset.AssetType, Double> entry : diversification.concentrationByType().entrySet()) {
				document.add(new Paragraph(String.format("  • %s: %.1f%%", entry.getKey(), entry.getValue() * 100)));
			}
			document.add(new Paragraph("\n"));
		}
		
		// Recommendations
		if (!diversification.recommendations().isEmpty()) {
			document.add(new Paragraph("Recommendations:").setBold());
			for (String rec : diversification.recommendations()) {
				document.add(new Paragraph("  • " + rec).setFontSize(10));
			}
			document.add(new Paragraph("\n"));
		}
	}
	
	private void addRiskSection(Document document, AssessPortfolioRiskUseCase.PortfolioRiskAssessment assessment) {
		addSectionTitle(document, "3. RISK ASSESSMENT");
		
		Table table = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1}));
		table.setWidth(UnitValue.createPercentValue(100));
		
		table.addHeaderCell(createHeaderCell("Total Risks"));
		table.addHeaderCell(createHeaderCell("Critical Risks"));
		table.addHeaderCell(createHeaderCell("Aggregated Score"));
		
		table.addCell(String.valueOf(assessment.totalRisks()));
		table.addCell(String.valueOf(assessment.criticalRisks().size()));
		table.addCell(String.format("%.0f", assessment.aggregatedRiskScore()));
		
		document.add(table);
		document.add(new Paragraph("\n"));
		
		// Critical Risks
		if (!assessment.criticalRisks().isEmpty()) {
			document.add(new Paragraph("Critical Risks:").setBold());
			for (Risk risk : assessment.criticalRisks()) {
				document.add(new Paragraph(String.format("  • %s (%s): %s", 
						risk.getName(), risk.getLevel(), risk.getDescription())).setFontSize(10));
			}
			document.add(new Paragraph("\n"));
		}
	}
	
	private void addMarketTrendsSection(Document document, PredictMarketTrendsUseCase.TrendPrediction trends) {
		addSectionTitle(document, "4. MARKET TRENDS PREDICTION");
		
		document.add(new Paragraph(String.format("Forecast Horizon: %d days", trends.forecastHorizonDays())));
		document.add(new Paragraph(String.format("Current Volatility: %.2f%%", 
				trends.volatilityForecast().currentVolatility() * 100)));
		document.add(new Paragraph(String.format("Predicted Volatility: %.2f%% (%s)", 
				trends.volatilityForecast().predictedVolatility() * 100,
				trends.volatilityForecast().regime())));
		document.add(new Paragraph("\n"));
		
		// Asset Forecasts
		if (!trends.assetForecasts().isEmpty()) {
			document.add(new Paragraph("Asset Forecasts:").setBold());
			for (Map.Entry<String, PredictMarketTrendsUseCase.AssetTrendForecast> entry : trends.assetForecasts().entrySet()) {
				PredictMarketTrendsUseCase.AssetTrendForecast forecast = entry.getValue();
				document.add(new Paragraph(String.format("  • %s: $%.2f → $%.2f (%s, %.1f%% confidence)", 
						forecast.ticker(), forecast.currentPrice(), forecast.predictedPrice(),
						forecast.trendDirection(), forecast.confidence() * 100)).setFontSize(10));
			}
			document.add(new Paragraph("\n"));
		}
		
		// Market Sentiment
		document.add(new Paragraph(String.format("Market Sentiment: %s (%.1f%% score)", 
				trends.marketSentiment().sentiment(),
				trends.marketSentiment().sentimentScore() * 100)));
		document.add(new Paragraph("\n"));
	}
	
	private void addRecommendationsSection(Document document, GenerateInvestmentRecommendationsUseCase.InvestmentRecommendations recommendations) {
		addSectionTitle(document, "5. INVESTMENT RECOMMENDATIONS");
		
		document.add(new Paragraph(String.format("Risk Profile: %s", recommendations.riskProfile())));
		document.add(new Paragraph(String.format("Diversification Score: %.1f", 
				recommendations.currentAssessment().diversificationScore())));
		document.add(new Paragraph(String.format("Risk Score: %.1f", 
				recommendations.currentAssessment().riskScore())));
		document.add(new Paragraph("\n"));
		
		// Rebalancing Recommendations
		if (!recommendations.rebalancingRecommendations().isEmpty()) {
			document.add(new Paragraph("Rebalancing Actions:").setBold());
			for (GenerateInvestmentRecommendationsUseCase.RebalancingRecommendation rec : recommendations.rebalancingRecommendations()) {
				document.add(new Paragraph(String.format("  • %s %s: %.1f%% → %.1f%%", 
						rec.action(), rec.ticker(), rec.currentWeight() * 100, rec.targetWeight() * 100)).setFontSize(10));
			}
			document.add(new Paragraph("\n"));
		}
		
		// New Asset Suggestions
		if (!recommendations.newAssetSuggestions().isEmpty()) {
			document.add(new Paragraph("New Asset Suggestions:").setBold());
			for (GenerateInvestmentRecommendationsUseCase.NewAssetSuggestion suggestion : recommendations.newAssetSuggestions()) {
				document.add(new Paragraph(String.format("  • %s (%s): %s - %.1f%%", 
						suggestion.assetName(), suggestion.type(), suggestion.rationale(),
						suggestion.suggestedWeight() * 100)).setFontSize(10));
			}
			document.add(new Paragraph("\n"));
		}
		
		// Actionable Insights
		if (!recommendations.actionableInsights().isEmpty()) {
			document.add(new Paragraph("Actionable Insights:").setBold());
			for (String insight : recommendations.actionableInsights()) {
				document.add(new Paragraph("  • " + insight).setFontSize(10));
			}
		}
	}
	
	private Cell createHeaderCell(String text) {
		return new Cell()
				.add(new Paragraph(text).setBold())
				.setBackgroundColor(ColorConstants.LIGHT_GRAY)
				.setTextAlignment(TextAlignment.CENTER);
	}
}
