package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyzePortfolioPerformanceUseCaseTest {

	@Mock
	private PortfolioRepository portfolioRepository;

	@Mock
	private AssetRepository assetRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private SecurityContext securityContext;

	@Mock
	private Authentication authentication;

	@InjectMocks
	private AnalyzePortfolioPerformanceUseCase analyzePortfolioPerformanceUseCase;

	private Portfolio testPortfolio;
	private List<Asset> testAssets;
	private User testUser;

	@BeforeEach
	void setUp() {
		testUser = User.builder()
				.id(1L)
				.username("testuser")
				.email("test@example.com")
				.build();

		testPortfolio = Portfolio.builder()
				.id(1L)
				.name("Test Portfolio")
				.totalValue(10000.0)
				.owner(testUser)
				.build();

		Asset asset1 = Asset.builder()
				.id(1L)
				.ticker("AAPL")
				.name("Apple Inc.")
				.type(Asset.AssetType.STOCK)
				.quantity(10.0)
				.currentPrice(150.0)
				.build();

		Asset asset2 = Asset.builder()
				.id(2L)
				.ticker("GOOGL")
				.name("Alphabet Inc.")
				.type(Asset.AssetType.STOCK)
				.quantity(5.0)
				.currentPrice(2800.0)
				.build();

		testAssets = Arrays.asList(asset1, asset2);

		when(securityContext.getAuthentication()).thenReturn(authentication);
		when(authentication.getName()).thenReturn("testuser");
		SecurityContextHolder.setContext(securityContext);
		when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
	}

	@Test
	void execute_ShouldAnalyzePerformance() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(testAssets);

		LocalDateTime startDate = LocalDateTime.now().minusMonths(1);
		LocalDateTime endDate = LocalDateTime.now();

		AnalyzePortfolioPerformanceUseCase.PerformanceAnalysis result = 
				analyzePortfolioPerformanceUseCase.execute(1L, startDate, endDate);

		assertNotNull(result);
		assertEquals(1L, result.portfolioId());
		assertEquals("Test Portfolio", result.portfolioName());
		assertTrue(result.currentValue() > 0);
		assertNotNull(result.assetContributions());
	}

	@Test
	void execute_ShouldThrowException_WhenPortfolioNotFound() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.empty());

		LocalDateTime startDate = LocalDateTime.now().minusMonths(1);
		LocalDateTime endDate = LocalDateTime.now();

		assertThrows(PortfolioValidationException.class, () -> 
			analyzePortfolioPerformanceUseCase.execute(1L, startDate, endDate)
		);
	}
}
