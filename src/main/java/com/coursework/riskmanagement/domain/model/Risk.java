package com.coursework.riskmanagement.domain.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Risk {
    private Long id;
    private String name;
    private String description;
    private RiskType type;
    private RiskLevel level;
    private Double probability;
    private Double impact;
    private Portfolio portfolio;
    private LocalDateTime identifiedAt;

    public enum RiskType {
        MARKET, CREDIT, OPERATIONAL, LIQUIDITY
    }

    public enum RiskLevel {
        LOW, MEDIUM, HIGH, CRITICAL
    }
}
