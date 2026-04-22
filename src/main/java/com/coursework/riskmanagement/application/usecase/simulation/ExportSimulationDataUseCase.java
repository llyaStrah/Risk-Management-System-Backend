package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.domain.exception.InvalidSimulationException;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.model.SimulationResult;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ExportSimulationDataUseCase {
	private final SimulationRepository simulationRepository;

	@Transactional(readOnly = true)
	public ExportData execute(Long simulationId, ExportFormat format) {
		Simulation simulation = simulationRepository.findById(simulationId)
				.orElseThrow(() -> new InvalidSimulationException("Simulation not found"));

		if (simulation.getStatus() != Simulation.SimulationStatus.COMPLETED) {
			throw new InvalidSimulationException("Cannot export incomplete simulation");
		}

		SimulationResult result = simulation.getResult();
		if (result == null) {
			throw new InvalidSimulationException("Simulation has no results");
		}

		String exportContent = switch (format) {
			case CSV -> generateCSV(simulation, result);
			case JSON -> generateJSON(simulation, result);
			case EXCEL -> generateExcel(simulation, result);
			case PDF -> generatePDF(simulation, result);
		};

		String filename = generateFilename(simulation, format);

		return new ExportData(
				simulationId,
				format,
				filename,
				exportContent,
				LocalDateTime.now()
		);
	}

	private String generateCSV(Simulation simulation, SimulationResult result) {
		StringBuilder csv = new StringBuilder();
		csv.append("Metric,Value\n");
		csv.append("Simulation Name,").append(simulation.getName()).append("\n");
		csv.append("Type,").append(simulation.getType()).append("\n");
		csv.append("Status,").append(simulation.getStatus()).append("\n");
		csv.append("VaR 95%,").append(result.getVar95()).append("\n");
		csv.append("VaR 99%,").append(result.getVar99()).append("\n");
		csv.append("CVaR 95%,").append(result.getCvar95()).append("\n");
		csv.append("CVaR 99%,").append(result.getCvar99()).append("\n");
		csv.append("Expected Return,").append(result.getExpectedReturn()).append("\n");
		csv.append("Standard Deviation,").append(result.getStandardDeviation()).append("\n");
		csv.append("Sharpe Ratio,").append(result.getSharpeRatio()).append("\n");
		csv.append("Max Drawdown,").append(result.getMaxDrawdown()).append("\n");
		return csv.toString();
	}

	private String generateJSON(Simulation simulation, SimulationResult result) {
		return String.format("""
				{
					"simulationId": %d,
					"name": "%s",
					"type": "%s",
					"status": "%s",
					"results": {
						"var95": %s,
						"var99": %s,
						"cvar95": %s,
						"cvar99": %s,
						"expectedReturn": %s,
						"standardDeviation": %s,
						"sharpeRatio": %s,
						"maxDrawdown": %s
					},
					"startedAt": "%s",
					"completedAt": "%s"
				}
				""",
				simulation.getId(),
				simulation.getName(),
				simulation.getType(),
				simulation.getStatus(),
				result.getVar95(),
				result.getVar99(),
				result.getCvar95(),
				result.getCvar99(),
				result.getExpectedReturn(),
				result.getStandardDeviation(),
				result.getSharpeRatio(),
				result.getMaxDrawdown(),
				simulation.getStartedAt(),
				simulation.getCompletedAt()
		);
	}

	private String generateExcel(Simulation simulation, SimulationResult result) {
		return "Excel format: " + generateCSV(simulation, result);
	}

	private String generatePDF(Simulation simulation, SimulationResult result) {
		return "PDF format: Simulation Report for " + simulation.getName();
	}

	private String generateFilename(Simulation simulation, ExportFormat format) {
		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
		String sanitizedName = simulation.getName().replaceAll("[^a-zA-Z0-9]", "_");
		return String.format("simulation_%s_%s.%s", sanitizedName, timestamp, format.name().toLowerCase());
	}

	public enum ExportFormat {
		CSV, JSON, EXCEL, PDF
	}

	public record ExportData(
			Long simulationId,
			ExportFormat format,
			String filename,
			String content,
			LocalDateTime exportedAt
	) {}
}
