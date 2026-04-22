package com.coursework.riskmanagement.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "simulation_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimulationResultEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "simulation_id")
    private SimulationEntity simulation;

    @Column(name = "var_95")
    private Double var95;

    @Column(name = "var_99")
    private Double var99;

    @Column(name = "cvar_95")
    private Double cvar95;

    @Column(name = "cvar_99")
    private Double cvar99;

    @Column(name = "expected_return")
    private Double expectedReturn;

    @Column(name = "standard_deviation")
    private Double standardDeviation;

    @Column(name = "sharpe_ratio")
    private Double sharpeRatio;

    @Column(name = "max_drawdown")
    private Double maxDrawdown;

    @Column(name = "result_data", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> resultData;
}
