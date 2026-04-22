package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAllPortfoliosUseCase {
    private final PortfolioRepository portfolioRepository;

    @Transactional(readOnly = true)
    public Page<Portfolio> execute(Pageable pageable) {
        return portfolioRepository.findAll(pageable);
    }
}
