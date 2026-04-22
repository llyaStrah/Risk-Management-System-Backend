package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetPortfolioByIdUseCase {
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Portfolio execute(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Portfolio portfolio = portfolioRepository.findById(id)
                .orElseThrow(() -> new PortfolioValidationException("Portfolio not found with id: " + id));
        
        // ANALYST and ADMIN can view any portfolio, USER can only view their own
        boolean isAnalystOrAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ANALYST") || role.getName().equals("ROLE_ADMIN"));
        
        if (!isAnalystOrAdmin) {
            if (portfolio.getOwner() == null || !portfolio.getOwner().getId().equals(user.getId())) {
                throw new AccessDeniedException("You don't have permission to access this portfolio");
            }
        }
        
        return portfolio;
    }
}
