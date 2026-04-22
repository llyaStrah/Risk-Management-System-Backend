package com.coursework.riskmanagement.presentation.controller;

import com.coursework.riskmanagement.application.dto.response.AssetResponse;
import com.coursework.riskmanagement.application.usecase.asset.UpdateAssetPricesUseCase;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.presentation.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class AssetController {
	
	private final UpdateAssetPricesUseCase updateAssetPricesUseCase;
	private final AssetMapper assetMapper;
	
	@PostMapping("/portfolio/{portfolioId}/update-prices")
	@PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
	public ResponseEntity<List<AssetResponse>> updateAssetPrices(@PathVariable Long portfolioId) {
		List<Asset> updatedAssets = updateAssetPricesUseCase.execute(portfolioId);
		List<AssetResponse> response = updatedAssets.stream()
				.map(assetMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}
}
