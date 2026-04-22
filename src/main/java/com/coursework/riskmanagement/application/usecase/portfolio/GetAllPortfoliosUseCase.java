package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetAllPortfoliosUseCase {
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<Portfolio> execute(Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // ANALYST and ADMIN can see all portfolios, USER sees only their own
        boolean isAnalystOrAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ANALYST") || role.getName().equals("ROLE_ADMIN"));
        
        if (isAnalystOrAdmin) {
            return portfolioRepository.findAll(pageable);
        }
        
        // Filter portfolios by current user
        List<Portfolio> allPortfolios = portfolioRepository.findAll();
        List<Portfolio> userPortfolios = allPortfolios.stream()
                .filter(portfolio -> portfolio.getOwner() != null &&
                                   portfolio.getOwner().getId().equals(user.getId()))
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), userPortfolios.size());
        
        return new PageImpl<>(userPortfolios.subList(start, end), pageable, userPortfolios.size());
    }
}
