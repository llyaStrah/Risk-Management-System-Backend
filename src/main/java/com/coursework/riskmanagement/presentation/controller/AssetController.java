package com.coursework.riskmanagement.presentation.controller;

import com.coursework.riskmanagement.application.dto.request.CreateAssetRequest;
import com.coursework.riskmanagement.application.dto.response.AssetResponse;
import com.coursework.riskmanagement.application.usecase.asset.*;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.presentation.mapper.AssetMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class AssetController {
	
	private final CreateAssetUseCase createAssetUseCase;
	private final GetAssetByIdUseCase getAssetByIdUseCase;
	private final GetAllAssetsUseCase getAllAssetsUseCase;
	private final GetAssetsByPortfolioUseCase getAssetsByPortfolioUseCase;
	private final UpdateAssetUseCase updateAssetUseCase;
	private final DeleteAssetUseCase deleteAssetUseCase;
	private final UpdateAssetPricesUseCase updateAssetPricesUseCase;
	private final UpdateAssetPriceUseCase updateAssetPriceUseCase;
	private final AssetMapper assetMapper;
	
	@GetMapping
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<Page<AssetResponse>> getAllAssets(Pageable pageable) {
		Page<Asset> assets = getAllAssetsUseCase.execute(pageable);
		return ResponseEntity.ok(assets.map(assetMapper::toResponse));
	}
	
	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<AssetResponse> getAssetById(@PathVariable Long id) {
		Asset asset = getAssetByIdUseCase.execute(id);
		return ResponseEntity.ok(assetMapper.toResponse(asset));
	}
	
	@GetMapping("/portfolio/{portfolioId}")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<List<AssetResponse>> getAssetsByPortfolio(@PathVariable Long portfolioId) {
		List<Asset> assets = getAssetsByPortfolioUseCase.execute(portfolioId);
		List<AssetResponse> response = assets.stream()
				.map(assetMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}
	
	@PostMapping
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<AssetResponse> createAsset(@Valid @RequestBody CreateAssetRequest request) {
		Asset asset = createAssetUseCase.execute(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(assetMapper.toResponse(asset));
	}
	
	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<AssetResponse> updateAsset(
			@PathVariable Long id,
			@Valid @RequestBody CreateAssetRequest request) {
		Asset asset = updateAssetUseCase.execute(id, request);
		return ResponseEntity.ok(assetMapper.toResponse(asset));
	}
	
	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
		deleteAssetUseCase.execute(id);
		return ResponseEntity.noContent().build();
	}
	
	@PostMapping("/{id}/update-price")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<AssetResponse> updateAssetPrice(@PathVariable Long id) {
		Asset asset = updateAssetPriceUseCase.execute(id);
		return ResponseEntity.ok(assetMapper.toResponse(asset));
	}
	
	@PostMapping("/portfolio/{portfolioId}/update-prices")
	@PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
	public ResponseEntity<List<AssetResponse>> updateAssetPrices(@PathVariable Long portfolioId) {
		List<Asset> updatedAssets = updateAssetPricesUseCase.execute(portfolioId);
		List<AssetResponse> response = updatedAssets.stream()
				.map(assetMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}
}
