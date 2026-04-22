package com.coursework.riskmanagement.application.usecase.simulation;

import com.coursework.riskmanagement.application.util.OwnershipValidator;
import com.coursework.riskmanagement.domain.exception.InvalidSimulationException;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.SimulationRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetSimulationResultsUseCase {
    private final SimulationRepository simulationRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Simulation execute(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Simulation simulation = simulationRepository.findById(id)
                .orElseThrow(() -> new InvalidSimulationException("Simulation not found with id: " + id));
        
        OwnershipValidator.validateSimulationOwnership(simulation, user);
        
        return simulation;
    }
}
