package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.exception.RiskNotFoundException;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetRiskByIdUseCase {
    private final RiskRepository riskRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Risk execute(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Risk risk = riskRepository.findById(id)
                .orElseThrow(() -> new RiskNotFoundException(id));
        
        // Check ownership through portfolio
        if (risk.getPortfolio() == null || 
                risk.getPortfolio().getOwner() == null || 
                !risk.getPortfolio().getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("You don't have permission to access this risk");
        }
        
        return risk;
    }
}
