package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.exception.RiskNotFoundException;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetRiskByIdUseCase {
    private final RiskRepository riskRepository;

    @Transactional(readOnly = true)
    public Risk execute(Long id) {
        return riskRepository.findById(id)
                .orElseThrow(() -> new RiskNotFoundException(id));
    }
}
