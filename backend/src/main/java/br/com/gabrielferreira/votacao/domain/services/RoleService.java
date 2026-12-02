package br.com.gabrielferreira.votacao.domain.services;

import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.exceptions.RoleNotFoundException;
import br.com.gabrielferreira.votacao.domain.repositories.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
}
