package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeletePortfolioUseCase {
    private final PortfolioRepository portfolioRepository;

    @Transactional
    public void execute(Long id) {
        if (!portfolioRepository.existsById(id)) {
            throw new PortfolioValidationException("Portfolio not found with id: " + id);
        }
        portfolioRepository.deleteById(id);
    }
}
