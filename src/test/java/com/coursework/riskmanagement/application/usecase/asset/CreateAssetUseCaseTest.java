package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.application.dto.request.CreateAssetRequest;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateAssetUseCaseTest {

	@Mock
	private AssetRepository assetRepository;

	@Mock
	private PortfolioRepository portfolioRepository;

	@InjectMocks
	private CreateAssetUseCase createAssetUseCase;

	private Portfolio testPortfolio;
	private CreateAssetRequest request;

	@BeforeEach
	void setUp() {
		testPortfolio = Portfolio.builder()
				.id(1L)
				.name("Test Portfolio")
				.totalValue(10000.0)
				.build();

		request = new CreateAssetRequest(
				"AAPL",
				"Apple Inc.",
				"STOCK",
				10.0,
				150.0,
				1L
		);
	}

	@Test
	void execute_ShouldCreateAsset_WhenValidRequest() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		
		Asset savedAsset = Asset.builder()
				.id(1L)
				.ticker("AAPL")
				.name("Apple Inc.")
				.type(Asset.AssetType.STOCK)
				.quantity(10.0)
				.currentPrice(150.0)
				.portfolio(testPortfolio)
				.build();
		
		when(assetRepository.save(any(Asset.class))).thenReturn(savedAsset);

		Asset result = createAssetUseCase.execute(request);

		assertNotNull(result);
		assertEquals("AAPL", result.getTicker());
		assertEquals("Apple Inc.", result.getName());
		assertEquals(Asset.AssetType.STOCK, result.getType());
		assertEquals(10.0, result.getQuantity());
		assertEquals(150.0, result.getCurrentPrice());
		verify(assetRepository, times(1)).save(any(Asset.class));
	}

	@Test
	void execute_ShouldThrowException_WhenPortfolioNotFound() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(RuntimeException.class, () -> createAssetUseCase.execute(request));
		verify(assetRepository, never()).save(any(Asset.class));
	}
}
