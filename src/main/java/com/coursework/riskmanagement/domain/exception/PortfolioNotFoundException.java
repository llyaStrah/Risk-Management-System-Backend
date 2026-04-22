package com.coursework.riskmanagement.domain.exception;

public class PortfolioNotFoundException extends RuntimeException {
	public PortfolioNotFoundException(String message) {
		super(message);
	}
}
