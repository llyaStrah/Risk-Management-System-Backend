package com.coursework.riskmanagement.application.usecase.user;

import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteUserUseCase {
	private final UserRepository userRepository;
	private final PortfolioRepository portfolioRepository;

	@Transactional
	public void execute(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("User not found"));

		// Delete all user's portfolios (cascade will delete assets, risks, simulations)
		portfolioRepository.findByOwnerId(userId).forEach(portfolio -> 
			portfolioRepository.deleteById(portfolio.getId())
		);

		userRepository.deleteById(userId);
	}
}
