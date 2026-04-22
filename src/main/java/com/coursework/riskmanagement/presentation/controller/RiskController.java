package com.coursework.riskmanagement.presentation.controller;

import com.coursework.riskmanagement.application.dto.request.CreateRiskRequest;
import com.coursework.riskmanagement.application.dto.request.UpdateRiskRequest;
import com.coursework.riskmanagement.application.dto.response.RiskResponse;
import com.coursework.riskmanagement.application.usecase.risk.*;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.valueobject.RiskMetrics;
import com.coursework.riskmanagement.infrastructure.report.PdfReportGenerator;
import com.coursework.riskmanagement.presentation.mapper.RiskMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/risks")
@RequiredArgsConstructor
public class RiskController {

    private final CreateRiskUseCase createRiskUseCase;
    private final GetRiskByIdUseCase getRiskByIdUseCase;
    private final GetAllRisksUseCase getAllRisksUseCase;
    private final UpdateRiskUseCase updateRiskUseCase;
    private final DeleteRiskUseCase deleteRiskUseCase;
    private final CalculateRiskMetricsUseCase calculateRiskMetricsUseCase;
    private final AssessPortfolioRiskUseCase assessPortfolioRiskUseCase;
    private final GenerateRiskReportUseCase generateRiskReportUseCase;
    private final PdfReportGenerator pdfReportGenerator;
    private final RiskMapper riskMapper;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<Page<RiskResponse>> getAllRisks(Pageable pageable) {
        Page<Risk> risks = getAllRisksUseCase.execute(pageable);
        return ResponseEntity.ok(risks.map(riskMapper::toResponse));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<RiskResponse> getRiskById(@PathVariable Long id) {
        Risk risk = getRiskByIdUseCase.execute(id);
        return ResponseEntity.ok(riskMapper.toResponse(risk));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<RiskResponse> createRisk(@Valid @RequestBody CreateRiskRequest request) {
        Risk risk = createRiskUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(riskMapper.toResponse(risk));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<RiskResponse> updateRisk(@PathVariable Long id,
                                                    @Valid @RequestBody UpdateRiskRequest request) {
        Risk risk = updateRiskUseCase.execute(id, request);
        return ResponseEntity.ok(riskMapper.toResponse(risk));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<Void> deleteRisk(@PathVariable Long id) {
        deleteRiskUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/metrics")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<RiskMetrics> calculateMetrics(@PathVariable Long id) {
        RiskMetrics metrics = calculateRiskMetricsUseCase.execute(id);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/portfolio/{id}/assess")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<AssessPortfolioRiskUseCase.PortfolioRiskAssessment> assessPortfolioRisk(
            @PathVariable Long id) {
        AssessPortfolioRiskUseCase.PortfolioRiskAssessment assessment = 
                assessPortfolioRiskUseCase.execute(id);
        return ResponseEntity.ok(assessment);
    }

    @PostMapping("/portfolio/{id}/report")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<byte[]> generateRiskReport(
            @PathVariable Long id,
            @RequestParam(defaultValue = "PDF") GenerateRiskReportUseCase.ReportFormat format) {
        GenerateRiskReportUseCase.RiskReport report = 
                generateRiskReportUseCase.execute(id, format);
        
        if (format == GenerateRiskReportUseCase.ReportFormat.PDF) {
            byte[] pdfBytes = pdfReportGenerator.generateRiskReport(report);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                    "risk-report-portfolio-" + id + ".pdf");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        }
        
        // For other formats, return JSON (future implementation)
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
