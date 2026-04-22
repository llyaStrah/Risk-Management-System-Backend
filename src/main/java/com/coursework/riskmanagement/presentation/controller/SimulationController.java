package com.coursework.riskmanagement.presentation.controller;

import com.coursework.riskmanagement.application.dto.request.SimulationRequest;
import com.coursework.riskmanagement.application.dto.response.SimulationResponse;
import com.coursework.riskmanagement.application.usecase.simulation.*;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.presentation.mapper.SimulationMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/simulations")
@RequiredArgsConstructor
public class SimulationController {

    private final GetAllSimulationsUseCase getAllSimulationsUseCase;
    private final RunMonteCarloSimulationUseCase runMonteCarloSimulationUseCase;
    private final GetSimulationResultsUseCase getSimulationResultsUseCase;
    private final DeleteSimulationUseCase deleteSimulationUseCase;
    private final CompareSimulationScenariosUseCase compareSimulationScenariosUseCase;
    private final ExportSimulationDataUseCase exportSimulationDataUseCase;
    private final AnalyzeSimulationResultsUseCase analyzeSimulationResultsUseCase;
    private final SimulationMapper simulationMapper;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<Page<SimulationResponse>> getAllSimulations(Pageable pageable) {
        Page<Simulation> simulations = getAllSimulationsUseCase.execute(pageable);
        return ResponseEntity.ok(simulations.map(simulationMapper::toResponse));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<SimulationResponse> getSimulationById(@PathVariable Long id) {
        Simulation simulation = getSimulationResultsUseCase.execute(id);
        return ResponseEntity.ok(simulationMapper.toResponse(simulation));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<SimulationResponse> runSimulation(@Valid @RequestBody SimulationRequest request) {
        Simulation simulation = runMonteCarloSimulationUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(simulationMapper.toResponse(simulation));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<Void> deleteSimulation(@PathVariable Long id) {
        deleteSimulationUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/results")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<SimulationResponse> getSimulationResults(@PathVariable Long id) {
        Simulation simulation = getSimulationResultsUseCase.execute(id);
        return ResponseEntity.ok(simulationMapper.toResponse(simulation));
    }

    @PostMapping("/compare")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<CompareSimulationScenariosUseCase.ComparisonResult> compareSimulations(
            @RequestBody List<Long> simulationIds) {
        CompareSimulationScenariosUseCase.ComparisonResult result = 
                compareSimulationScenariosUseCase.execute(simulationIds);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}/export")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<ExportSimulationDataUseCase.ExportData> exportSimulation(
            @PathVariable Long id,
            @RequestParam(defaultValue = "CSV") ExportSimulationDataUseCase.ExportFormat format) {
        ExportSimulationDataUseCase.ExportData exportData = 
                exportSimulationDataUseCase.execute(id, format);
        return ResponseEntity.ok(exportData);
    }

    @GetMapping("/{id}/analyze")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<AnalyzeSimulationResultsUseCase.ResultAnalysis> analyzeResults(
            @PathVariable Long id) {
        AnalyzeSimulationResultsUseCase.ResultAnalysis analysis = 
                analyzeSimulationResultsUseCase.execute(id);
        return ResponseEntity.ok(analysis);
    }
}
