package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.application.dto.request.UpdateRiskRequest;
import com.coursework.riskmanagement.domain.exception.RiskNotFoundException;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateRiskUseCase {
    private final RiskRepository riskRepository;

    @Transactional
    public Risk execute(Long id, UpdateRiskRequest request) {
        Risk risk = riskRepository.findById(id)
                .orElseThrow(() -> new RiskNotFoundException(id));

        Optional.ofNullable(request.name()).ifPresent(risk::setName);
        Optional.ofNullable(request.description()).ifPresent(risk::setDescription);
        Optional.ofNullable(request.type()).ifPresent(type -> risk.setType(Risk.RiskType.valueOf(type)));
        Optional.ofNullable(request.level()).ifPresent(level -> risk.setLevel(Risk.RiskLevel.valueOf(level)));
        Optional.ofNullable(request.probability()).ifPresent(risk::setProbability);
        Optional.ofNullable(request.impact()).ifPresent(risk::setImpact);

        return riskRepository.save(risk);
    }
}
