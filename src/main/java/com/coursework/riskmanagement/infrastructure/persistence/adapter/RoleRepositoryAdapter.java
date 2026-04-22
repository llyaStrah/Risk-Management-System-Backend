package com.coursework.riskmanagement.infrastructure.persistence.adapter;

import com.coursework.riskmanagement.domain.model.Role;
import com.coursework.riskmanagement.domain.repository.RoleRepository;
import com.coursework.riskmanagement.infrastructure.persistence.entity.RoleEntity;
import com.coursework.riskmanagement.infrastructure.persistence.repository.JpaRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RoleRepositoryAdapter implements RoleRepository {
	private final JpaRoleRepository jpaRoleRepository;
	private final EntityMapper entityMapper;

	@Override
	public Role save(Role role) {
		RoleEntity entity = entityMapper.toRoleEntity(role);
		RoleEntity saved = jpaRoleRepository.save(entity);
		return entityMapper.toRoleDomain(saved);
	}

	@Override
	public Optional<Role> findById(Long id) {
		return jpaRoleRepository.findById(id)
				.map(entityMapper::toRoleDomain);
	}

	@Override
	public Optional<Role> findByName(String name) {
		return jpaRoleRepository.findByName(name)
				.map(entityMapper::toRoleDomain);
	}

	@Override
	public List<Role> findAll() {
		return jpaRoleRepository.findAll().stream()
				.map(entityMapper::toRoleDomain)
				.collect(Collectors.toList());
	}

	@Override
	public void deleteById(Long id) {
		jpaRoleRepository.deleteById(id);
	}
}
