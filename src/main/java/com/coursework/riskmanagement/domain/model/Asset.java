package com.coursework.riskmanagement.domain.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset {
    private Long id;
    private String ticker;
    private String name;
    private AssetType type;
    private Double quantity;
    private Double currentPrice;
    private Portfolio portfolio;
    private LocalDateTime createdAt;

    public enum AssetType {
        STOCK, BOND, COMMODITY, CRYPTO
    }
}
