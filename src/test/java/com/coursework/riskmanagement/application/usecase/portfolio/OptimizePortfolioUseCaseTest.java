package com.coursework.riskmanagement.application.usecase.portfolio;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptimizePortfolioUseCaseTest {

	@Mock
	private PortfolioRepository portfolioRepository;

	@Mock
	private AssetRepository assetRepository;

	@InjectMocks
	private OptimizePortfolioUseCase optimizePortfolioUseCase;

	private Portfolio testPortfolio;
	private List<Asset> testAssets;

	@BeforeEach
	void setUp() {
		testPortfolio = Portfolio.builder()
				.id(1L)
				.name("Test Portfolio")
				.totalValue(10000.0)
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
	}

	@Test
	void execute_ShouldOptimizePortfolio_WithMaximizeSharpeRatio() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(testAssets);

		OptimizePortfolioUseCase.OptimizationResult result = 
				optimizePortfolioUseCase.execute(1L, OptimizePortfolioUseCase.OptimizationStrategy.MAXIMIZE_SHARPE_RATIO);

		assertNotNull(result);
		assertEquals(1L, result.portfolioId());
		assertEquals(OptimizePortfolioUseCase.OptimizationStrategy.MAXIMIZE_SHARPE_RATIO, result.strategy());
		assertNotNull(result.currentWeights());
		assertNotNull(result.optimizedWeights());
		assertTrue(result.expectedReturn() >= 0);
		assertTrue(result.expectedRisk() >= 0);
		assertEquals(2, result.optimizedWeights().size());
	}

	@Test
	void execute_ShouldOptimizePortfolio_WithEqualWeight() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(testAssets);

		OptimizePortfolioUseCase.OptimizationResult result = 
				optimizePortfolioUseCase.execute(1L, OptimizePortfolioUseCase.OptimizationStrategy.EQUAL_WEIGHT);

		assertNotNull(result);
		result.optimizedWeights().values().forEach(weight -> 
			assertEquals(0.5, weight, 0.01)
		);
	}

	@Test
	void execute_ShouldThrowException_WhenPortfolioNotFound() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(PortfolioValidationException.class, () -> 
			optimizePortfolioUseCase.execute(1L, OptimizePortfolioUseCase.OptimizationStrategy.MAXIMIZE_SHARPE_RATIO)
		);
	}

	@Test
	void execute_ShouldThrowException_WhenNoAssets() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(Arrays.asList());

		assertThrows(PortfolioValidationException.class, () -> 
			optimizePortfolioUseCase.execute(1L, OptimizePortfolioUseCase.OptimizationStrategy.MAXIMIZE_SHARPE_RATIO)
		);
	}
}
