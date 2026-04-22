package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetPortfolioByIdUseCase {
    private final PortfolioRepository portfolioRepository;

    @Transactional(readOnly = true)
    public Portfolio execute(Long id) {
        return portfolioRepository.findById(id)
                .orElseThrow(() -> new PortfolioValidationException("Portfolio not found with id: " + id));
    }
}
