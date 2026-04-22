package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.exception.RiskNotFoundException;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import com.coursework.riskmanagement.domain.valueobject.RiskMetrics;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CalculateRiskMetricsUseCase {
    private final RiskRepository riskRepository;

    @Transactional(readOnly = true)
    public RiskMetrics execute(Long id) {
        Risk risk = riskRepository.findById(id)
                .orElseThrow(() -> new RiskNotFoundException(id));

        // Simplified calculation - in real scenario would use complex algorithms
        double expectedLoss = risk.getProbability() * risk.getImpact();
        double var = expectedLoss * 1.645; // 95% confidence
        double cvar = expectedLoss * 2.0;
        double stdDev = Math.sqrt(risk.getProbability() * Math.pow(risk.getImpact(), 2));

        return new RiskMetrics(var, cvar, expectedLoss, stdDev, 1.0, 0.5);
    }
}
