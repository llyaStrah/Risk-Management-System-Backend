package com.coursework.riskmanagement.infrastructure.persistence.adapter;

import com.coursework.riskmanagement.domain.model.*;
import com.coursework.riskmanagement.domain.valueobject.MonteCarloParameters;
import com.coursework.riskmanagement.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class EntityMapper {

    public UserEntity toUserEntity(User user) {
        if (user == null) return null;
        return UserEntity.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRoles().stream()
                        .map(this::toRoleEntity)
                        .collect(Collectors.toSet()))
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public User toUserDomain(UserEntity entity) {
        if (entity == null) return null;
        return User.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .roles(entity.getRoles().stream()
                        .map(this::toRoleDomain)
                        .collect(Collectors.toSet()))
                .enabled(entity.isEnabled())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public RoleEntity toRoleEntity(Role role) {
        if (role == null) return null;
        return RoleEntity.builder()
                .id(role.getId())
                .name(role.getName())
                .build();
    }

    public Role toRoleDomain(RoleEntity entity) {
        if (entity == null) return null;
        return Role.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }

    public RiskEntity toRiskEntity(Risk risk) {
        if (risk == null) return null;
        RiskEntity entity = RiskEntity.builder()
                .id(risk.getId())
                .name(risk.getName())
                .description(risk.getDescription())
                .type(risk.getType())
                .level(risk.getLevel())
                .probability(risk.getProbability())
                .impact(risk.getImpact())
                .identifiedAt(risk.getIdentifiedAt())
                .build();
        
        if (risk.getPortfolio() != null) {
            PortfolioEntity portfolioEntity = new PortfolioEntity();
            portfolioEntity.setId(risk.getPortfolio().getId());
            entity.setPortfolio(portfolioEntity);
        }
        
        return entity;
    }

    public Risk toRiskDomain(RiskEntity entity) {
        if (entity == null) return null;
        Risk risk = Risk.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .type(entity.getType())
                .level(entity.getLevel())
                .probability(entity.getProbability())
                .impact(entity.getImpact())
                .identifiedAt(entity.getIdentifiedAt())
                .build();
        
        if (entity.getPortfolio() != null) {
            Portfolio.PortfolioBuilder builder = Portfolio.builder()
                    .id(entity.getPortfolio().getId())
                    .name(entity.getPortfolio().getName());
            
            // Load owner for ownership validation
            if (entity.getPortfolio().getOwner() != null) {
                User owner = User.builder()
                        .id(entity.getPortfolio().getOwner().getId())
                        .username(entity.getPortfolio().getOwner().getUsername())
                        .email(entity.getPortfolio().getOwner().getEmail())
                        .build();
                builder.owner(owner);
            }
            
            Portfolio portfolio = builder.build();
            risk.setPortfolio(portfolio);
        }
        
        return risk;
    }

    public Risk toRisk(RiskEntity entity) {
        return toRiskDomain(entity);
    }

    public PortfolioEntity toPortfolioEntity(Portfolio portfolio) {
        if (portfolio == null) return null;
        PortfolioEntity entity = PortfolioEntity.builder()
                .id(portfolio.getId())
                .name(portfolio.getName())
                .totalValue(portfolio.getTotalValue())
                .createdAt(portfolio.getCreatedAt())
                .updatedAt(portfolio.getUpdatedAt())
                .build();
        
        if (portfolio.getOwner() != null) {
            UserEntity userEntity = new UserEntity();
            userEntity.setId(portfolio.getOwner().getId());
            entity.setOwner(userEntity);
        }
        
        return entity;
    }

    public Portfolio toPortfolioDomain(PortfolioEntity entity) {
        if (entity == null) return null;
        Portfolio portfolio = Portfolio.builder()
                .id(entity.getId())
                .name(entity.getName())
                .totalValue(entity.getTotalValue())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
        
        if (entity.getOwner() != null) {
            User owner = User.builder()
                    .id(entity.getOwner().getId())
                    .username(entity.getOwner().getUsername())
                    .email(entity.getOwner().getEmail())
                    .build();
            portfolio.setOwner(owner);
        }
        
        if (entity.getAssets() != null) {
            portfolio.setAssets(entity.getAssets().stream()
                    .map(this::toAssetDomain)
                    .collect(Collectors.toList()));
        }
        
        return portfolio;
    }

    public Portfolio toPortfolio(PortfolioEntity entity) {
        return toPortfolioDomain(entity);
    }

    public AssetEntity toAssetEntity(Asset asset) {
        if (asset == null) return null;
        AssetEntity entity = AssetEntity.builder()
                .id(asset.getId())
                .ticker(asset.getTicker())
                .name(asset.getName())
                .type(asset.getType())
                .quantity(asset.getQuantity())
                .currentPrice(asset.getCurrentPrice())
                .createdAt(asset.getCreatedAt())
                .build();
        
        if (asset.getPortfolio() != null) {
            PortfolioEntity portfolioEntity = new PortfolioEntity();
            portfolioEntity.setId(asset.getPortfolio().getId());
            entity.setPortfolio(portfolioEntity);
        }
        
        return entity;
    }

    public Asset toAssetDomain(AssetEntity entity) {
        if (entity == null) return null;
        Asset asset = Asset.builder()
                .id(entity.getId())
                .ticker(entity.getTicker())
                .name(entity.getName())
                .type(entity.getType())
                .quantity(entity.getQuantity())
                .currentPrice(entity.getCurrentPrice())
                .createdAt(entity.getCreatedAt())
                .build();
        
        if (entity.getPortfolio() != null) {
            Portfolio.PortfolioBuilder builder = Portfolio.builder()
                    .id(entity.getPortfolio().getId())
                    .name(entity.getPortfolio().getName());
            
            // Load owner for ownership validation
            if (entity.getPortfolio().getOwner() != null) {
                User owner = User.builder()
                        .id(entity.getPortfolio().getOwner().getId())
                        .username(entity.getPortfolio().getOwner().getUsername())
                        .email(entity.getPortfolio().getOwner().getEmail())
                        .build();
                builder.owner(owner);
            }
            
            Portfolio portfolio = builder.build();
            asset.setPortfolio(portfolio);
        }
        
        return asset;
    }

    public Asset toAsset(AssetEntity entity) {
        return toAssetDomain(entity);
    }

    public SimulationEntity toSimulationEntity(Simulation simulation) {
        if (simulation == null) return null;
        SimulationEntity entity = SimulationEntity.builder()
                .id(simulation.getId())
                .name(simulation.getName())
                .type(simulation.getType())
                .status(simulation.getStatus())
                .iterations(simulation.getParameters() != null ? simulation.getParameters().iterations() : null)
                .timeHorizon(simulation.getParameters() != null ? simulation.getParameters().timeHorizon() : null)
                .confidenceLevel(simulation.getParameters() != null ? simulation.getParameters().confidenceLevel() : null)
                .startedAt(simulation.getStartedAt())
                .completedAt(simulation.getCompletedAt())
                .createdAt(simulation.getCreatedAt())
                .build();
        
        if (simulation.getPortfolio() != null) {
            PortfolioEntity portfolioEntity = new PortfolioEntity();
            portfolioEntity.setId(simulation.getPortfolio().getId());
            entity.setPortfolio(portfolioEntity);
        }
        
        if (simulation.getResult() != null) {
            SimulationResultEntity resultEntity = SimulationResultEntity.builder()
                    .id(simulation.getResult().getId())
                    .var95(simulation.getResult().getVar95())
                    .var99(simulation.getResult().getVar99())
                    .cvar95(simulation.getResult().getCvar95())
                    .cvar99(simulation.getResult().getCvar99())
                    .expectedReturn(simulation.getResult().getExpectedReturn())
                    .standardDeviation(simulation.getResult().getStandardDeviation())
                    .sharpeRatio(simulation.getResult().getSharpeRatio())
                    .maxDrawdown(simulation.getResult().getMaxDrawdown())
                    .resultData(simulation.getResult().getResultData())
                    .simulation(entity)
                    .build();
            entity.setResult(resultEntity);
        }
        
        return entity;
    }

    public Simulation toSimulationDomain(SimulationEntity entity) {
        if (entity == null) return null;
        
        MonteCarloParameters parameters = null;
        if (entity.getIterations() != null && entity.getTimeHorizon() != null && entity.getConfidenceLevel() != null) {
            parameters = new MonteCarloParameters(
                entity.getIterations(),
                entity.getTimeHorizon(),
                entity.getConfidenceLevel(),
                "NORMAL"
            );
        }
        
        SimulationResult result = null;
        if (entity.getResult() != null) {
            result = SimulationResult.builder()
                    .id(entity.getResult().getId())
                    .var95(entity.getResult().getVar95())
                    .var99(entity.getResult().getVar99())
                    .cvar95(entity.getResult().getCvar95())
                    .cvar99(entity.getResult().getCvar99())
                    .expectedReturn(entity.getResult().getExpectedReturn())
                    .standardDeviation(entity.getResult().getStandardDeviation())
                    .sharpeRatio(entity.getResult().getSharpeRatio())
                    .maxDrawdown(entity.getResult().getMaxDrawdown())
                    .resultData(entity.getResult().getResultData())
                    .build();
        }
        
        Portfolio portfolio = null;
        if (entity.getPortfolio() != null) {
            Portfolio.PortfolioBuilder builder = Portfolio.builder()
                    .id(entity.getPortfolio().getId())
                    .name(entity.getPortfolio().getName())
                    .totalValue(entity.getPortfolio().getTotalValue());
            
            // Load owner for ownership validation
            if (entity.getPortfolio().getOwner() != null) {
                User owner = User.builder()
                        .id(entity.getPortfolio().getOwner().getId())
                        .username(entity.getPortfolio().getOwner().getUsername())
                        .email(entity.getPortfolio().getOwner().getEmail())
                        .build();
                builder.owner(owner);
            }
            
            portfolio = builder.build();
        }
        
        return Simulation.builder()
                .id(entity.getId())
                .name(entity.getName())
                .type(entity.getType())
                .status(entity.getStatus())
                .parameters(parameters)
                .portfolio(portfolio)
                .startedAt(entity.getStartedAt())
                .completedAt(entity.getCompletedAt())
                .createdAt(entity.getCreatedAt())
                .result(result)
                .build();
    }

    public Simulation toSimulation(SimulationEntity entity) {
        return toSimulationDomain(entity);
    }

    public SimulationResultEntity toSimulationResultEntity(SimulationResult result) {
        if (result == null) return null;
        SimulationResultEntity entity = SimulationResultEntity.builder()
                .id(result.getId())
                .var95(result.getVar95())
                .var99(result.getVar99())
                .cvar95(result.getCvar95())
                .cvar99(result.getCvar99())
                .expectedReturn(result.getExpectedReturn())
                .standardDeviation(result.getStandardDeviation())
                .sharpeRatio(result.getSharpeRatio())
                .maxDrawdown(result.getMaxDrawdown())
                .resultData(result.getResultData())
                .build();
        
        if (result.getSimulation() != null) {
            SimulationEntity simulationEntity = new SimulationEntity();
            simulationEntity.setId(result.getSimulation().getId());
            entity.setSimulation(simulationEntity);
        }
        
        return entity;
    }

    public SimulationResult toSimulationResultDomain(SimulationResultEntity entity) {
        if (entity == null) return null;
        return SimulationResult.builder()
                .id(entity.getId())
                .var95(entity.getVar95())
                .var99(entity.getVar99())
                .cvar95(entity.getCvar95())
                .cvar99(entity.getCvar99())
                .expectedReturn(entity.getExpectedReturn())
                .standardDeviation(entity.getStandardDeviation())
                .sharpeRatio(entity.getSharpeRatio())
                .maxDrawdown(entity.getMaxDrawdown())
                .resultData(entity.getResultData())
                .build();
    }
}
