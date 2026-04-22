package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.exception.RiskNotFoundException;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteRiskUseCase {
    private final RiskRepository riskRepository;

    @Transactional
    public void execute(Long id) {
        if (!riskRepository.existsById(id)) {
            throw new RiskNotFoundException(id);
        }
        riskRepository.deleteById(id);
    }
}
