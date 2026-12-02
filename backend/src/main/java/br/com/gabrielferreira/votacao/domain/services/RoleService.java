package br.com.gabrielferreira.votacao.domain.services;

import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.exceptions.RoleNotFoundException;
import br.com.gabrielferreira.votacao.domain.repositories.RoleRepository;
import br.com.gabrielferreira.votacao.domain.repositories.filter.role.RoleFilter;
import br.com.gabrielferreira.votacao.domain.specs.RoleSpec;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleService {

    private final RoleRepository repository;

    public RoleEntity findByAuthority(String authority) {
        log.info("Request to find role by authority: {}", authority);
        RoleEntity roleEntity = repository.findByAuthority(authority)
                .orElseThrow(() -> new RoleNotFoundException(authority));
        log.info("Found role: {}", roleEntity);
        return roleEntity;
    }

    public RoleEntity findById(UUID id) {
        log.info("Request to find role by id: {}", id);
        RoleEntity roleEntity = repository.findByIdExternalUuid(id)
                .orElseThrow(() -> new RoleNotFoundException(id));
        log.info("Found role: {}", roleEntity);
        return roleEntity;
    }

    public List<RoleEntity> findAll() {
        log.info("Request to find all roles");
        List<RoleEntity> roles = repository.findAllByOrderByAuthorityAsc();
        log.info("Found {} roles", roles.size());
        return roles;
    }

    public Page<RoleEntity> findRolesByAssociateId(
            UUID associateId,
            UUID roleId,
            String description,
            String authority,
            Pageable pageable
    ) {
        log.info("Request to find roles for associate with id : {}", associateId);
        RoleFilter filter = getRoleFilter(
                associateId,
                roleId,
                description,
                authority
        );
        Page<RoleEntity> roles = repository.findAll(new RoleSpec(filter), pageable);
        log.info("Found {} roles for associate with id : {}", roles.getTotalElements(), associateId);
        return roles;
    }

    private RoleFilter getRoleFilter(UUID associateId, UUID roleId, String description, String authority) {
        return RoleFilter.builder()
                .associateId(associateId)
                .roleId(roleId)
                .description(description)
                .authority(authority)
                .build();
    }
}
