package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.application.dto.request.CreateRiskRequest;
import com.coursework.riskmanagement.application.util.OwnershipValidator;
import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CreateRiskUseCase {
    private final RiskRepository riskRepository;
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    @Transactional
    public Risk execute(CreateRiskRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Portfolio portfolio = portfolioRepository.findById(request.portfolioId())
                .orElseThrow(() -> new PortfolioValidationException("Portfolio not found"));

        OwnershipValidator.validatePortfolioOwnership(portfolio, user);

        Risk risk = Risk.builder()
                .name(request.name())
                .description(request.description())
                .type(Risk.RiskType.valueOf(request.type()))
                .level(Risk.RiskLevel.valueOf(request.level()))
                .probability(request.probability())
                .impact(request.impact())
                .portfolio(portfolio)
                .identifiedAt(LocalDateTime.now())
                .build();

        return riskRepository.save(risk);
    }
}
