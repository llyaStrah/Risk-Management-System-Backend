package com.coursework.riskmanagement.application.usecase.risk;

import com.coursework.riskmanagement.domain.exception.PortfolioValidationException;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.repository.PortfolioRepository;
import com.coursework.riskmanagement.domain.repository.RiskRepository;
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
class AssessPortfolioRiskUseCaseTest {

	@Mock
	private RiskRepository riskRepository;

	@Mock
	private PortfolioRepository portfolioRepository;

	@InjectMocks
	private AssessPortfolioRiskUseCase assessPortfolioRiskUseCase;

	private Portfolio testPortfolio;
	private List<Risk> testRisks;

	@BeforeEach
	void setUp() {
		testPortfolio = Portfolio.builder()
				.id(1L)
				.name("Test Portfolio")
				.totalValue(10000.0)
				.build();

		Risk risk1 = Risk.builder()
				.id(1L)
				.name("Market Risk")
				.description("Market volatility risk")
				.type(Risk.RiskType.MARKET)
				.level(Risk.RiskLevel.HIGH)
				.probability(0.7)
				.impact(5000.0)
				.portfolio(testPortfolio)
				.build();

		Risk risk2 = Risk.builder()
				.id(2L)
				.name("Credit Risk")
				.description("Counterparty default risk")
				.type(Risk.RiskType.CREDIT)
				.level(Risk.RiskLevel.MEDIUM)
				.probability(0.3)
				.impact(2000.0)
				.portfolio(testPortfolio)
				.build();

		Risk risk3 = Risk.builder()
				.id(3L)
				.name("Liquidity Risk")
				.description("Asset liquidity risk")
				.type(Risk.RiskType.LIQUIDITY)
				.level(Risk.RiskLevel.CRITICAL)
				.probability(0.9)
				.impact(8000.0)
				.portfolio(testPortfolio)
				.build();

		testRisks = Arrays.asList(risk1, risk2, risk3);
	}

	@Test
	void execute_ShouldAssessRisks() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(riskRepository.findByPortfolioId(1L)).thenReturn(testRisks);

		AssessPortfolioRiskUseCase.PortfolioRiskAssessment result = 
				assessPortfolioRiskUseCase.execute(1L);

		assertNotNull(result);
		assertEquals(1L, result.portfolioId());
		assertEquals("Test Portfolio", result.portfolioName());
		assertEquals(3, result.totalRisks());
		assertTrue(result.aggregatedRiskScore() > 0);
		assertNotNull(result.risksByLevel());
		assertNotNull(result.risksByType());
		assertNotNull(result.criticalRisks());
	}

	@Test
	void execute_ShouldIdentifyCriticalRisks() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(riskRepository.findByPortfolioId(1L)).thenReturn(testRisks);

		AssessPortfolioRiskUseCase.PortfolioRiskAssessment result = 
				assessPortfolioRiskUseCase.execute(1L);

		assertFalse(result.criticalRisks().isEmpty(), "Should identify critical risks");
		assertTrue(result.criticalRisks().stream()
				.anyMatch(r -> r.getLevel() == Risk.RiskLevel.CRITICAL));
	}

	@Test
	void execute_ShouldGroupRisksByLevel() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.of(testPortfolio));
		when(riskRepository.findByPortfolioId(1L)).thenReturn(testRisks);

		AssessPortfolioRiskUseCase.PortfolioRiskAssessment result = 
				assessPortfolioRiskUseCase.execute(1L);

		assertNotNull(result.risksByLevel());
		assertTrue(result.risksByLevel().containsKey(Risk.RiskLevel.HIGH));
		assertTrue(result.risksByLevel().containsKey(Risk.RiskLevel.MEDIUM));
		assertTrue(result.risksByLevel().containsKey(Risk.RiskLevel.CRITICAL));
	}

	@Test
	void execute_ShouldThrowException_WhenPortfolioNotFound() {
		when(portfolioRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(PortfolioValidationException.class, () -> 
			assessPortfolioRiskUseCase.execute(1L)
		);
	}
}
