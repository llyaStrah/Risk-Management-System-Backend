package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAllRisksUseCase {
    private final RiskRepository riskRepository;

    @Transactional(readOnly = true)
    public Page<Risk> execute(Pageable pageable) {
        return riskRepository.findAll(pageable);
    }
}
