package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetAllAssetsUseCase {
	private final AssetRepository assetRepository;
	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public Page<Asset> execute(Pageable pageable) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		// ANALYST and ADMIN can see all assets, USER sees only their own
		boolean isAnalystOrAdmin = user.getRoles().stream()
				.anyMatch(role -> role.getName().equals("ROLE_ANALYST") || role.getName().equals("ROLE_ADMIN"));
		
		if (isAnalystOrAdmin) {
			return assetRepository.findAll(pageable);
		}
		
		// Filter assets by user's portfolios
		List<Asset> allAssets = assetRepository.findAll();
		List<Asset> userAssets = allAssets.stream()
				.filter(asset -> asset.getPortfolio() != null &&
								asset.getPortfolio().getOwner() != null &&
								asset.getPortfolio().getOwner().getId().equals(user.getId()))
				.collect(Collectors.toList());
		
		int start = (int) pageable.getOffset();
		int end = Math.min((start + pageable.getPageSize()), userAssets.size());
		
		return new PageImpl<>(userAssets.subList(start, end), pageable, userAssets.size());
	}
}
