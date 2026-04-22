package com.coursework.riskmanagement.application.util;

import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.Portfolio;
import com.coursework.riskmanagement.domain.model.Risk;
import com.coursework.riskmanagement.domain.model.Simulation;
import com.coursework.riskmanagement.domain.model.User;
import org.springframework.security.access.AccessDeniedException;

public class OwnershipValidator {

	public static void validatePortfolioOwnership(Portfolio portfolio, User user) {
		if (portfolio.getOwner() == null || !portfolio.getOwner().getId().equals(user.getId())) {
			throw new AccessDeniedException("You don't have permission to access this portfolio");
		}
	}

	public static void validateAssetOwnership(Asset asset, User user) {
		if (asset.getPortfolio() == null ||
				asset.getPortfolio().getOwner() == null ||
				!asset.getPortfolio().getOwner().getId().equals(user.getId())) {
			throw new AccessDeniedException("You don't have permission to access this asset");
		}
	}

	public static void validateRiskOwnership(Risk risk, User user) {
		if (risk.getPortfolio() == null ||
				risk.getPortfolio().getOwner() == null ||
				!risk.getPortfolio().getOwner().getId().equals(user.getId())) {
			throw new AccessDeniedException("You don't have permission to access this risk");
		}
	}

	public static void validateSimulationOwnership(Simulation simulation, User user) {
		if (simulation.getPortfolio() == null ||
				simulation.getPortfolio().getOwner() == null ||
				!simulation.getPortfolio().getOwner().getId().equals(user.getId())) {
			throw new AccessDeniedException("You don't have permission to access this simulation");
		}
	}
}
