package com.coursework.riskmanagement.presentation.controller;

import com.coursework.riskmanagement.application.dto.request.CreatePortfolioRequest;
import com.coursework.riskmanagement.application.dto.response.PortfolioResponse;
import com.coursework.riskmanagement.application.usecase.portfolio.*;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.infrastructure.report.ComprehensivePdfReportGenerator;
import com.coursework.riskmanagement.presentation.mapper.PortfolioMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/portfolios")
@RequiredArgsConstructor
public class PortfolioController {

    private final CreatePortfolioUseCase createPortfolioUseCase;
    private final GetPortfolioByIdUseCase getPortfolioByIdUseCase;
    private final GetAllPortfoliosUseCase getAllPortfoliosUseCase;
    private final DeletePortfolioUseCase deletePortfolioUseCase;
    private final OptimizePortfolioUseCase optimizePortfolioUseCase;
    private final RebalancePortfolioUseCase rebalancePortfolioUseCase;
    private final AnalyzePortfolioPerformanceUseCase analyzePortfolioPerformanceUseCase;
    private final CalculatePortfolioDiversificationUseCase calculatePortfolioDiversificationUseCase;
    private final GeneratePortfolioReportUseCase generatePortfolioReportUseCase;
    private final ComprehensivePdfReportGenerator comprehensivePdfReportGenerator;
    private final PortfolioMapper portfolioMapper;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<Page<PortfolioResponse>> getAllPortfolios(Pageable pageable) {
        Page<Portfolio> portfolios = getAllPortfoliosUseCase.execute(pageable);
        return ResponseEntity.ok(portfolios.map(portfolioMapper::toResponse));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<PortfolioResponse> getPortfolioById(@PathVariable Long id) {
        Portfolio portfolio = getPortfolioByIdUseCase.execute(id);
        return ResponseEntity.ok(portfolioMapper.toResponse(portfolio));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<PortfolioResponse> createPortfolio(@Valid @RequestBody CreatePortfolioRequest request) {
        Portfolio portfolio = createPortfolioUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(portfolioMapper.toResponse(portfolio));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<Void> deletePortfolio(@PathVariable Long id) {
        deletePortfolioUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/optimize")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<OptimizePortfolioUseCase.OptimizationResult> optimizePortfolio(
            @PathVariable Long id,
            @RequestParam(defaultValue = "MAXIMIZE_SHARPE_RATIO") 
            OptimizePortfolioUseCase.OptimizationStrategy strategy) {
        OptimizePortfolioUseCase.OptimizationResult result = 
                optimizePortfolioUseCase.execute(id, strategy);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/rebalance")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<RebalancePortfolioUseCase.RebalancingPlan> rebalancePortfolio(
            @PathVariable Long id,
            @RequestBody Map<Long, Double> targetWeights) {
        RebalancePortfolioUseCase.RebalancingPlan plan = 
                rebalancePortfolioUseCase.execute(id, targetWeights);
        return ResponseEntity.ok(plan);
    }

    @GetMapping("/{id}/performance")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<AnalyzePortfolioPerformanceUseCase.PerformanceAnalysis> analyzePerformance(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
            LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
            LocalDateTime endDate) {
        if (startDate == null) startDate = LocalDateTime.now().minusMonths(1);
        if (endDate == null) endDate = LocalDateTime.now();
        
        AnalyzePortfolioPerformanceUseCase.PerformanceAnalysis analysis = 
                analyzePortfolioPerformanceUseCase.execute(id, startDate, endDate);
        return ResponseEntity.ok(analysis);
    }

    @GetMapping("/{id}/diversification")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<CalculatePortfolioDiversificationUseCase.DiversificationAnalysis> 
            calculateDiversification(@PathVariable Long id) {
        CalculatePortfolioDiversificationUseCase.DiversificationAnalysis analysis = 
                calculatePortfolioDiversificationUseCase.execute(id);
        return ResponseEntity.ok(analysis);
    }
    
    @PostMapping("/{id}/report")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<byte[]> generateComprehensiveReport(
            @PathVariable Long id,
            @RequestParam(defaultValue = "PDF") GeneratePortfolioReportUseCase.ReportFormat format) {
        GeneratePortfolioReportUseCase.ComprehensivePortfolioReport report = 
                generatePortfolioReportUseCase.execute(id, format);
        
        if (format == GeneratePortfolioReportUseCase.ReportFormat.PDF) {
            byte[] pdfBytes = comprehensivePdfReportGenerator.generatePortfolioReport(report);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                    "portfolio-report-" + id + ".pdf");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        }
        
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
