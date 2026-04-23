package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.application.dto.request.CreatePortfolioRequest;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreatePortfolioUseCaseTest {

	@Mock
	private PortfolioRepository portfolioRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private SecurityContext securityContext;

	@Mock
	private Authentication authentication;

	@InjectMocks
	private CreatePortfolioUseCase createPortfolioUseCase;

	private User testUser;
	private CreatePortfolioRequest request;

	@BeforeEach
	void setUp() {
		testUser = User.builder()
				.id(1L)
				.username("testuser")
				.email("test@example.com")
				.build();

		request = new CreatePortfolioRequest("Test Portfolio", 10000.0);

		when(securityContext.getAuthentication()).thenReturn(authentication);
		when(authentication.getName()).thenReturn("testuser");
		SecurityContextHolder.setContext(securityContext);
	}

	@Test
	void execute_ShouldCreatePortfolio_WhenValidRequest() {
		when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
		
		Portfolio savedPortfolio = Portfolio.builder()
				.id(1L)
				.name("Test Portfolio")
				.totalValue(10000.0)
				.owner(testUser)
				.build();
		
		when(portfolioRepository.save(any(Portfolio.class))).thenReturn(savedPortfolio);

		Portfolio result = createPortfolioUseCase.execute(request);

		assertNotNull(result);
		assertEquals("Test Portfolio", result.getName());
		assertEquals(10000.0, result.getTotalValue());
		assertEquals(testUser, result.getOwner());
		verify(portfolioRepository, times(1)).save(any(Portfolio.class));
	}

	@Test
	void execute_ShouldThrowException_WhenUserNotFound() {
		when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());

		assertThrows(RuntimeException.class, () -> createPortfolioUseCase.execute(request));
		verify(portfolioRepository, never()).save(any(Portfolio.class));
	}
}
