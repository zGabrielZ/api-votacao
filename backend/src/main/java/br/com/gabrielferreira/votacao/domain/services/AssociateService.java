package br.com.gabrielferreira.votacao.domain.services;

import br.com.gabrielferreira.votacao.domain.entities.AssociateEntity;
import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.exceptions.AssociateNotFoundException;
import br.com.gabrielferreira.votacao.domain.exceptions.BusinessException;
import br.com.gabrielferreira.votacao.domain.exceptions.EntityInUseException;
import br.com.gabrielferreira.votacao.domain.exceptions.RoleNotFoundException;
import br.com.gabrielferreira.votacao.domain.repositories.AssociateRepository;
import br.com.gabrielferreira.votacao.domain.repositories.filter.associate.AssociateFilter;
import br.com.gabrielferreira.votacao.domain.repositories.projection.AssociateDuplicateCheck;
import br.com.gabrielferreira.votacao.domain.specs.AssociateSpec;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssociateService {

    private final AssociateRepository repository;

    private final RoleService roleService;

    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AssociateEntity create(AssociateEntity associateEntity) {
        log.info("Request to save associate : {}", associateEntity);

        validateDuplicateDocumentNumber(associateEntity.getDocumentNumber());
        validateDuplicateEmail(associateEntity.getEmail());

        RoleEntity associateRole = roleService.findByAuthority("ROLE_ASSOCIATE");
        associateEntity.setRoles(new HashSet<>(Set.of(associateRole)));
        associateEntity.setPassword(passwordEncoder.encode(associateEntity.getPassword()));
        associateEntity = repository.save(associateEntity);
        log.info("Saved associate : {}", associateEntity);
        return associateEntity;
    }

    public AssociateEntity findById(UUID id) {
        log.info("Request to find associate by id : {}", id);
        AssociateEntity associateEntity = repository.findByIdExternalUuid(id)
                .orElseThrow(() -> new AssociateNotFoundException(id));
        log.info("Found associate : {}", associateEntity);
        return associateEntity;
    }

    public RoleEntity findRole(UUID associateId, UUID roleId) {
        return repository.findRoleByAssociateIdAndRoleId(associateId, roleId)
                .orElseThrow(() -> new RoleNotFoundException(roleId));
    }

    @Transactional
    public AssociateEntity update(UUID id, AssociateEntity associateEntity) {
        log.info("Request to update associate with id : {}", id);
        AssociateEntity existingAssociate = findById(id);

        if (!existingAssociate.getEmail().equals(associateEntity.getEmail())) {
            validateDuplicateEmail(associateEntity.getEmail());
        }

        existingAssociate.setName(associateEntity.getName());
        existingAssociate.setEmail(associateEntity.getEmail());
        existingAssociate.setPassword(associateEntity.getPassword());
        existingAssociate = repository.save(existingAssociate);
        log.info("Updated associate : {}", existingAssociate);
        return existingAssociate;
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Request to delete associate with id : {}", id);
        AssociateEntity associateEntity = findById(id);

        try {
            repository.delete(associateEntity);
            repository.flush();
            log.info("Deleted associate with id : {}", id);
        } catch (DataIntegrityViolationException ex) {
            log.error("Associate with id : {} is in use", id);
            throw new EntityInUseException("Cannot delete associate because it is in use");
        }
    }

    public Page<AssociateEntity> findAll(AssociateFilter filter, Pageable pageable) {
        log.info("Request to find all associates with filter : {} and pageable : {}", filter, pageable);
        Page<AssociateEntity> associates = repository.findAll(new AssociateSpec(filter), pageable);
        log.info("Found {} associates", associates.getTotalElements());
        return associates;
    }

    @Transactional
    public void addRole(UUID associateId, UUID roleId) {
        log.info("Request to add role with id : {} to associate with id : {}", roleId, associateId);
        AssociateEntity associateEntity = findById(associateId);
        RoleEntity roleEntity = roleService.findById(roleId);

        associateEntity.getRoles().add(roleEntity);
        repository.save(associateEntity);
        log.info("Added role with id : {} to associate with id : {}", roleId, associateId);
    }

    @Transactional
    public void removeRole(UUID associateId, UUID roleId) {
        log.info("Request to remove role with id : {} from associate with id : {}", roleId, associateId);
        AssociateEntity associateEntity = findById(associateId);
        roleService.findById(roleId);

        boolean hasRole = associateEntity.getRoles().stream()
                .anyMatch(role -> roleId.equals(role.getIdExternalUuid()));
        if (hasRole && associateEntity.getRoles().size() == 1) {
            throw new BusinessException("Associate must have at least one role");
        }

        associateEntity.getRoles().removeIf(role -> roleId.equals(role.getIdExternalUuid()));
        repository.save(associateEntity);
        log.info("Removed role with id : {} from associate with id : {}", roleId, associateId);
    }

    private void validateDuplicateDocumentNumber(String documentNumber) {
        AssociateDuplicateCheck result = repository.existsDocumentNumber(documentNumber);
        if (result != null && result.getTotalMatches() > 0) {
            throw new BusinessException("Associate with this document number already exists");
        }
    }

    private void validateDuplicateEmail(String email) {
        AssociateDuplicateCheck result = repository.existsEmail(email);
        if (result != null && result.getTotalMatches() > 0) {
            throw new BusinessException("Associate with this email already exists");
        }
    }
}
