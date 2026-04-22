package com.coursework.riskmanagement.domain.exception;

public class RiskNotFoundException extends RuntimeException {
    public RiskNotFoundException(String message) {
        super(message);
    }
    
    public RiskNotFoundException(Long id) {
        super("Risk not found with id: " + id);
    }
}
