package com.coursework.riskmanagement.infrastructure.persistence.adapter;

import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.infrastructure.persistence.entity.AssetEntity;
import com.coursework.riskmanagement.infrastructure.persistence.repository.JpaAssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AssetRepositoryAdapter implements AssetRepository {

	private final JpaAssetRepository jpaAssetRepository;
	private final EntityMapper entityMapper;

	@Override
	public Asset save(Asset asset) {
		AssetEntity entity = entityMapper.toAssetEntity(asset);
		AssetEntity saved = jpaAssetRepository.save(entity);
		return entityMapper.toAsset(saved);
	}

	@Override
	public Optional<Asset> findById(Long id) {
		return jpaAssetRepository.findById(id)
				.map(entityMapper::toAsset);
	}

	@Override
	public List<Asset> findAll() {
		return jpaAssetRepository.findAll().stream()
				.map(entityMapper::toAsset)
				.collect(Collectors.toList());
	}

	@Override
	public Page<Asset> findAll(Pageable pageable) {
		return jpaAssetRepository.findAll(pageable)
				.map(entityMapper::toAsset);
	}

	@Override
	public List<Asset> findByPortfolioId(Long portfolioId) {
		return jpaAssetRepository.findByPortfolioId(portfolioId).stream()
				.map(entityMapper::toAsset)
				.collect(Collectors.toList());
	}

	@Override
	public Optional<Asset> findByTicker(String ticker) {
		return jpaAssetRepository.findByTicker(ticker)
				.map(entityMapper::toAsset);
	}

	@Override
	public void deleteById(Long id) {
		jpaAssetRepository.deleteById(id);
	}

	@Override
	public boolean existsById(Long id) {
		return jpaAssetRepository.existsById(id);
	}
}
