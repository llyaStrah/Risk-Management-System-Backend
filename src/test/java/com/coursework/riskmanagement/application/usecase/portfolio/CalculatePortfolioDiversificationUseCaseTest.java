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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculatePortfolioDiversificationUseCaseTest {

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
	private CalculatePortfolioDiversificationUseCase calculatePortfolioDiversificationUseCase;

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
				.type(Asset.AssetType.STOCK)
				.quantity(10.0)
				.currentPrice(150.0)
				.build();

		Asset asset2 = Asset.builder()
				.id(2L)
				.ticker("GOOGL")
				.type(Asset.AssetType.STOCK)
				.quantity(5.0)
				.currentPrice(2800.0)
				.build();

		Asset asset3 = Asset.builder()
				.id(3L)
				.ticker("BND")
				.type(Asset.AssetType.BOND)
				.quantity(20.0)
				.currentPrice(100.0)
				.build();

		testAssets = Arrays.asList(asset1, asset2, asset3);

		when(securityContext.getAuthentication()).thenReturn(authentication);
		when(authentication.getName()).thenReturn("testuser");
		SecurityContextHolder.setContext(securityContext);
		when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
	}

	@Test
	void execute_ShouldCalculateDiversification() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(testAssets);

		CalculatePortfolioDiversificationUseCase.DiversificationAnalysis result = 
				calculatePortfolioDiversificationUseCase.execute(1L);

		assertNotNull(result);
		assertEquals(1L, result.portfolioId());
		assertEquals("Test Portfolio", result.portfolioName());
		assertEquals(3, result.numberOfAssets());
		assertTrue(result.herfindahlIndex() >= 0 && result.herfindahlIndex() <= 1);
		assertNotNull(result.concentrationByType());
		assertNotNull(result.recommendations());
	}

	@Test
	void execute_ShouldCalculateHHI() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(testAssets);

		CalculatePortfolioDiversificationUseCase.DiversificationAnalysis result = 
				calculatePortfolioDiversificationUseCase.execute(1L);

		assertTrue(result.herfindahlIndex() > 0, "HHI should be positive");
		assertTrue(result.herfindahlIndex() <= 1, "HHI should not exceed 1");
	}

	@Test
	void execute_ShouldThrowException_WhenPortfolioNotFound() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(PortfolioValidationException.class, () -> 
			calculatePortfolioDiversificationUseCase.execute(1L)
		);
	}
}
