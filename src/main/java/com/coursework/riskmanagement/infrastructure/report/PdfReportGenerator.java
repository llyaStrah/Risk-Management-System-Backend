package com.coursework.riskmanagement.infrastructure.report;

import com.coursework.riskmanagement.application.usecase.risk.AssessPortfolioRiskUseCase;
import com.coursework.riskmanagement.application.usecase.risk.GenerateRiskReportUseCase;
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
public class PdfReportGenerator {
	
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
	
	public byte[] generateRiskReport(GenerateRiskReportUseCase.RiskReport report) {
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			PdfWriter writer = new PdfWriter(baos);
			PdfDocument pdf = new PdfDocument(writer);
			Document document = new Document(pdf);
			
			// Title
			Paragraph title = new Paragraph("RISK ASSESSMENT REPORT")
					.setFontSize(20)
					.setBold()
					.setTextAlignment(TextAlignment.CENTER);
			document.add(title);
			
			// Portfolio info
			document.add(new Paragraph("Portfolio: " + report.portfolioName()).setFontSize(14).setBold());
			document.add(new Paragraph("Generated: " + report.generatedAt().format(DATE_FORMATTER)).setFontSize(10));
			document.add(new Paragraph("\n"));
			
			// Summary section
			document.add(new Paragraph("EXECUTIVE SUMMARY").setFontSize(14).setBold());
			AssessPortfolioRiskUseCase.PortfolioRiskAssessment assessment = report.assessment();
			
			Table summaryTable = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1, 1}));
			summaryTable.setWidth(UnitValue.createPercentValue(100));
			
			summaryTable.addHeaderCell(createHeaderCell("Total Risks"));
			summaryTable.addHeaderCell(createHeaderCell("Critical Risks"));
			summaryTable.addHeaderCell(createHeaderCell("Aggregated Score"));
			summaryTable.addHeaderCell(createHeaderCell("Risk Types"));
			
			summaryTable.addCell(String.valueOf(assessment.totalRisks()));
			summaryTable.addCell(String.valueOf(assessment.criticalRisks().size()));
			summaryTable.addCell(String.format("%.0f", assessment.aggregatedRiskScore()));
			summaryTable.addCell(String.valueOf(assessment.risksByType().size()));
			
			document.add(summaryTable);
			document.add(new Paragraph("\n"));
			
			// Risks by level
			document.add(new Paragraph("RISKS BY LEVEL").setFontSize(14).setBold());
			Table levelTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}));
			levelTable.setWidth(UnitValue.createPercentValue(50));
			
			levelTable.addHeaderCell(createHeaderCell("Level"));
			levelTable.addHeaderCell(createHeaderCell("Count"));
			
			assessment.risksByLevel().forEach((level, count) -> {
				levelTable.addCell(level.toString());
				levelTable.addCell(String.valueOf(count));
			});
			
			document.add(levelTable);
			document.add(new Paragraph("\n"));
			
			// Critical risks details
			if (!assessment.criticalRisks().isEmpty()) {
				document.add(new Paragraph("CRITICAL RISKS DETAILS").setFontSize(14).setBold());
				
				for (Risk risk : assessment.criticalRisks()) {
					Table riskTable = new Table(UnitValue.createPercentArray(new float[]{1, 3}));
					riskTable.setWidth(UnitValue.createPercentValue(100));
					
					riskTable.addCell(createBoldCell("Name:"));
					riskTable.addCell(risk.getName());
					
					riskTable.addCell(createBoldCell("Level:"));
					Cell levelCell = new Cell().add(new Paragraph(risk.getLevel().toString()));
					if (risk.getLevel() == Risk.RiskLevel.CRITICAL) {
						levelCell.setBackgroundColor(ColorConstants.RED).setFontColor(ColorConstants.WHITE);
					} else if (risk.getLevel() == Risk.RiskLevel.HIGH) {
						levelCell.setBackgroundColor(ColorConstants.ORANGE);
					}
					riskTable.addCell(levelCell);
					
					riskTable.addCell(createBoldCell("Type:"));
					riskTable.addCell(risk.getType().toString());
					
					riskTable.addCell(createBoldCell("Description:"));
					riskTable.addCell(risk.getDescription() != null ? risk.getDescription() : "N/A");
					
					riskTable.addCell(createBoldCell("Probability:"));
					riskTable.addCell(String.format("%.0f%%", (risk.getProbability() != null ? risk.getProbability() : 0.0) * 100));
					
					riskTable.addCell(createBoldCell("Impact:"));
					riskTable.addCell(String.format("$%.2f", risk.getImpact() != null ? risk.getImpact() : 0.0));
					
					document.add(riskTable);
					document.add(new Paragraph("\n"));
				}
			}
			
			// Risk distribution
			document.add(new Paragraph("RISK DISTRIBUTION BY TYPE").setFontSize(14).setBold());
			Table distTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}));
			distTable.setWidth(UnitValue.createPercentValue(50));
			
			distTable.addHeaderCell(createHeaderCell("Type"));
			distTable.addHeaderCell(createHeaderCell("Score"));
			
			report.riskDistribution().forEach((type, score) -> {
				distTable.addCell(type.toString());
				distTable.addCell(String.format("%.2f", score));
			});
			
			document.add(distTable);
			document.add(new Paragraph("\n"));
			
			// Recommendations
			document.add(new Paragraph("RECOMMENDATIONS").setFontSize(14).setBold());
			for (int i = 0; i < report.recommendations().size(); i++) {
				document.add(new Paragraph((i + 1) + ". " + report.recommendations().get(i)));
			}
			document.add(new Paragraph("\n"));
			
			// Historical analysis
			document.add(new Paragraph("HISTORICAL ANALYSIS").setFontSize(14).setBold());
			document.add(new Paragraph(report.historicalAnalysis()));
			
			// Footer
			document.add(new Paragraph("\n\n"));
			document.add(new Paragraph("--- End of Report ---")
					.setTextAlignment(TextAlignment.CENTER)
					.setFontSize(10)
					.setItalic());
			
			document.close();
			
			log.info("PDF report generated successfully for portfolio {}", report.portfolioId());
			return baos.toByteArray();
			
		} catch (Exception e) {
			log.error("Error generating PDF report: {}", e.getMessage(), e);
			throw new RuntimeException("Failed to generate PDF report", e);
		}
	}
	
	private Cell createHeaderCell(String text) {
		return new Cell()
				.add(new Paragraph(text).setBold())
				.setBackgroundColor(ColorConstants.LIGHT_GRAY)
				.setTextAlignment(TextAlignment.CENTER);
	}
	
	private Cell createBoldCell(String text) {
		return new Cell().add(new Paragraph(text).setBold());
	}
}
