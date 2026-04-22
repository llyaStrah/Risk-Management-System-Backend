package com.coursework.riskmanagement.domain.exception;

public class AssetNotFoundException extends RuntimeException {
	public AssetNotFoundException(String message) {
		super(message);
	}
}
