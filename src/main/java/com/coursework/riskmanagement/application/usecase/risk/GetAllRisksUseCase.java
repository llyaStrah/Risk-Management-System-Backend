package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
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
public class GetAllRisksUseCase {
    private final RiskRepository riskRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<Risk> execute(Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // ANALYST and ADMIN can see all risks, USER sees only their own
        boolean isAnalystOrAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ANALYST") || role.getName().equals("ROLE_ADMIN"));
        
        if (isAnalystOrAdmin) {
            return riskRepository.findAll(pageable);
        }
        
        // Filter risks by user's portfolios
        List<Risk> allRisks = riskRepository.findAll();
        List<Risk> userRisks = allRisks.stream()
                .filter(risk -> risk.getPortfolio() != null &&
                              risk.getPortfolio().getOwner() != null &&
                              risk.getPortfolio().getOwner().getId().equals(user.getId()))
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), userRisks.size());
        
        return new PageImpl<>(userRisks.subList(start, end), pageable, userRisks.size());
    }
}
