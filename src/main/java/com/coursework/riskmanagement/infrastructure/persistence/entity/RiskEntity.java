package com.coursework.riskmanagement.infrastructure.persistence.entity;

import com.coursework.riskmanagement.domain.model.Risk;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "risks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class RiskEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Risk.RiskType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Risk.RiskLevel level;

    @Column
    private Double probability;

    @Column
    private Double impact;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id")
    private PortfolioEntity portfolio;

    @CreatedDate
    @Column(name = "identified_at", nullable = false, updatable = false)
    private LocalDateTime identifiedAt;
}
