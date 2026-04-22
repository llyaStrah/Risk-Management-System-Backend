package com.coursework.riskmanagement.domain.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Portfolio {
    private Long id;
    private String name;
    private User owner;
    @Builder.Default
    private List<Asset> assets = new ArrayList<>();
    private Double totalValue;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
