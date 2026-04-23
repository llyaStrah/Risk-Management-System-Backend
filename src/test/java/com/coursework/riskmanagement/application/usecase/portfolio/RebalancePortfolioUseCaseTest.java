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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RebalancePortfolioUseCaseTest {

	@Mock
	private PortfolioRepository portfolioRepository;

	@Mock
	private AssetRepository assetRepository;

	@InjectMocks
	private RebalancePortfolioUseCase rebalancePortfolioUseCase;

	private Portfolio testPortfolio;
	private List<Asset> testAssets;
	private Map<Long, Double> targetWeights;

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
				.quantity(10.0)
				.currentPrice(150.0)
				.build();

		Asset asset2 = Asset.builder()
				.id(2L)
				.ticker("GOOGL")
				.quantity(5.0)
				.currentPrice(2800.0)
				.build();

		testAssets = Arrays.asList(asset1, asset2);

		targetWeights = new HashMap<>();
		targetWeights.put(1L, 0.5);
		targetWeights.put(2L, 0.5);
	}

	@Test
	void execute_ShouldGenerateRebalancingPlan() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(testAssets);

		RebalancePortfolioUseCase.RebalancingPlan result = 
				rebalancePortfolioUseCase.execute(1L, targetWeights);

		assertNotNull(result);
		assertEquals(1L, result.portfolioId());
		assertNotNull(result.currentWeights());
		assertNotNull(result.targetWeights());
		assertNotNull(result.deviations());
		assertNotNull(result.transactions());
		assertTrue(result.transactionCosts() >= 0);
		assertTrue(result.taxImpact() >= 0);
		assertEquals(10000.0, result.totalValue());
	}

	@Test
	void execute_ShouldCalculateTransactionCosts() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(testAssets);

		RebalancePortfolioUseCase.RebalancingPlan result = 
				rebalancePortfolioUseCase.execute(1L, targetWeights);

		assertTrue(result.transactionCosts() > 0, "Transaction costs should be positive");
	}

	@Test
	void execute_ShouldThrowException_WhenPortfolioNotFound() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(PortfolioValidationException.class, () -> 
			rebalancePortfolioUseCase.execute(1L, targetWeights)
		);
	}

	@Test
	void execute_ShouldThrowException_WhenNoAssets() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(assetRepository.findByPortfolioId(1L)).thenReturn(Arrays.asList());

		assertThrows(PortfolioValidationException.class, () -> 
			rebalancePortfolioUseCase.execute(1L, targetWeights)
		);
	}
}
