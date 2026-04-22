package com.coursework.riskmanagement.application.usecase.asset;

import com.coursework.riskmanagement.domain.exception.AssetNotFoundException;
import com.coursework.riskmanagement.domain.model.Asset;
import com.coursework.riskmanagement.domain.model.User;
import com.coursework.riskmanagement.domain.repository.AssetRepository;
import com.coursework.riskmanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteAssetUseCase {
	private final AssetRepository assetRepository;
	private final UserRepository userRepository;

	@Transactional
	public void execute(Long id) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		Asset asset = assetRepository.findById(id)
				.orElseThrow(() -> new AssetNotFoundException("Asset not found with id: " + id));
		
		// ADMIN can delete any asset, others can only delete their own
		boolean isAdmin = user.getRoles().stream()
				.anyMatch(role -> role.getName().equals("ROLE_ADMIN"));
		
		if (!isAdmin) {
			if (asset.getPortfolio() == null || 
					asset.getPortfolio().getOwner() == null || 
					!asset.getPortfolio().getOwner().getId().equals(user.getId())) {
				throw new AccessDeniedException("You don't have permission to delete this asset");
			}
		}
		
		assetRepository.deleteById(id);
	}
}
