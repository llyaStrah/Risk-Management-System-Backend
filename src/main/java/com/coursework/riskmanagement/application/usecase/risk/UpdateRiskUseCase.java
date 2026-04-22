package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.application.dto.request.UpdateRiskRequest;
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

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateRiskUseCase {
    private final RiskRepository riskRepository;
    private final UserRepository userRepository;

    @Transactional
    public Risk execute(Long id, UpdateRiskRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Risk risk = riskRepository.findById(id)
                .orElseThrow(() -> new RiskNotFoundException(id));

        // ADMIN can update any risk, others can only update their own
        boolean isAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ADMIN"));
        
        if (!isAdmin) {
            OwnershipValidator.validateRiskOwnership(risk, user);
        }

        Optional.ofNullable(request.name()).ifPresent(risk::setName);
        Optional.ofNullable(request.description()).ifPresent(risk::setDescription);
        Optional.ofNullable(request.type()).ifPresent(type -> risk.setType(Risk.RiskType.valueOf(type)));
        Optional.ofNullable(request.level()).ifPresent(level -> risk.setLevel(Risk.RiskLevel.valueOf(level)));
        Optional.ofNullable(request.probability()).ifPresent(risk::setProbability);
        Optional.ofNullable(request.impact()).ifPresent(risk::setImpact);

        return riskRepository.save(risk);
    }
}
