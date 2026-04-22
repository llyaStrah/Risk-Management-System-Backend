package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.application.util.OwnershipValidator;
import com.coursework.riskmanagement.domain.exception.RiskNotFoundException;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteRiskUseCase {
    private final RiskRepository riskRepository;
    private final UserRepository userRepository;

    @Transactional
    public void execute(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Risk risk = riskRepository.findById(id)
                .orElseThrow(() -> new RiskNotFoundException(id));
        
        // ADMIN can delete any risk, others can only delete their own
        boolean isAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ADMIN"));
        
        if (!isAdmin) {
            OwnershipValidator.validateRiskOwnership(risk, user);
        }
        
        riskRepository.deleteById(id);
    }
}
