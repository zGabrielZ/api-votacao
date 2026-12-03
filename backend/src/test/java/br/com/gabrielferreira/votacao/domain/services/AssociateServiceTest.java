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
import br.com.gabrielferreira.votacao.utils.DocumentUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Unit tests for AssociateService")
@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AssociateServiceTest {

    @InjectMocks
    private AssociateService service;

    @Mock
    private AssociateRepository repository;

    @Mock
    private RoleService roleService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AssociateEntity associateEntity;

    private UUID associateId;

    @BeforeEach
    void setUp() {
        associateId = UUID.fromString("33333333-3333-4333-8333-333333333333");
        associateEntity = AssociateEntity.builder()
                .id(1L)
                .idExternalUuid(associateId)
                .name("Ana Costa")
                .email("ana@email.com")
                .password("123456")
                .documentNumber(DocumentUtils.generateCpf())
                .build();
    }

    @Test
    @Order(1)
    void givenAssociateExistsWhenFindByIdThenReturnAssociate() {
        when(repository.findByIdExternalUuid(associateId))
                .thenReturn(Optional.of(associateEntity));

        AssociateEntity found = service.findById(associateId);

        assertNotNull(found);
        assertEquals(associateId, found.getIdExternalUuid());
        assertEquals("Ana Costa", found.getName());
        verify(repository).findByIdExternalUuid(associateId);
    }

    @Test
    @Order(2)
    void givenAssociateNotFoundWhenFindByIdThenThrow() {
        when(repository.findByIdExternalUuid(associateId))
                .thenReturn(Optional.empty());

        AssociateNotFoundException ex = assertThrows(AssociateNotFoundException.class, () -> service.findById(associateId));

        assertEquals("Associate not found with ID: " + associateId, ex.getMessage());
        verify(repository).findByIdExternalUuid(associateId);
    }

    @Test
    @Order(3)
    void givenNoDuplicateDataWhenCreateThenReturnSavedAssociate() {
        String documentNumber = DocumentUtils.generateCpf();
        AssociateEntity newAssociate = AssociateEntity.builder()
                .name("Maria Souza")
                .email("maria@email.com")
                .password("Password@123")
                .documentNumber(documentNumber)
                .build();

        AssociateDuplicateCheck emptyCheck = () -> 0L;
        RoleEntity associateRole = RoleEntity.builder()
                .id(1L)
                .description("Associate")
                .authority("ROLE_ASSOCIATE")
                .build();
        when(roleService.findByAuthority("ROLE_ASSOCIATE")).thenReturn(associateRole);
        when(repository.existsDocumentNumber(documentNumber)).thenReturn(emptyCheck);
        when(repository.existsEmail("maria@email.com")).thenReturn(emptyCheck);
        when(repository.save(any(AssociateEntity.class))).thenAnswer(invocation -> {
            AssociateEntity entity = invocation.getArgument(0);
            entity.setId(10L);
            entity.setIdExternalUuid(UUID.randomUUID());
            return entity;
        });
        when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        AssociateEntity saved = service.create(newAssociate);

        assertNotNull(saved);
        assertEquals("Maria Souza", saved.getName());
        assertEquals("maria@email.com", saved.getEmail());
        assertEquals(documentNumber, saved.getDocumentNumber());
        assertEquals(Set.of(associateRole), saved.getRoles());
        verify(roleService).findByAuthority("ROLE_ASSOCIATE");
        verify(repository).existsDocumentNumber(documentNumber);
        verify(repository).existsEmail("maria@email.com");
        verify(repository).save(any(AssociateEntity.class));
    }

    @Test
    @Order(4)
    void givenExistingDocumentNumberWhenCreateThenThrowBusinessException() {
        String documentNumber = DocumentUtils.generateCpf();
        AssociateEntity newAssociate = AssociateEntity.builder()
                .name("Maria Souza")
                .email("maria@email.com")
                .password("Password@123")
                .documentNumber(documentNumber)
                .build();

        AssociateDuplicateCheck duplicateCheck = () -> 1L;
        when(repository.existsDocumentNumber(documentNumber)).thenReturn(duplicateCheck);

        BusinessException exception = assertThrows(BusinessException.class, () -> service.create(newAssociate));

        assertEquals("Associate with this document number already exists", exception.getMessage());
        verify(repository).existsDocumentNumber(documentNumber);
    }

    @Test
    @Order(5)
    void givenExistingEmailWhenCreateThenThrowBusinessException() {
        String documentNumber = DocumentUtils.generateCpf();
        AssociateEntity newAssociate = AssociateEntity.builder()
                .name("Maria Souza")
                .email("maria@email.com")
                .password("Password@123")
                .documentNumber(documentNumber)
                .build();

        AssociateDuplicateCheck emptyCheck = () -> 0L;
        AssociateDuplicateCheck duplicateCheck = () -> 1L;
        when(repository.existsDocumentNumber(documentNumber)).thenReturn(emptyCheck);
        when(repository.existsEmail("maria@email.com")).thenReturn(duplicateCheck);

        BusinessException exception = assertThrows(BusinessException.class, () -> service.create(newAssociate));

        assertEquals("Associate with this email already exists", exception.getMessage());
        verify(repository).existsDocumentNumber(documentNumber);
        verify(repository).existsEmail("maria@email.com");
    }

    @Test
    @Order(6)
    void givenValidDataWhenUpdateThenReturnUpdatedAssociate() {
        AssociateEntity updateData = AssociateEntity.builder()
                .name("Updated Name")
                .email("updated@email.com")
                .password("UpdatedPassword@123")
                .documentNumber(DocumentUtils.generateCpf())
                .build();

        AssociateDuplicateCheck emptyCheck = () -> 0L;
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(repository.existsEmail("updated@email.com")).thenReturn(emptyCheck);
        when(repository.save(any(AssociateEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AssociateEntity updated = service.update(associateId, updateData);

        assertNotNull(updated);
        assertEquals("Updated Name", updated.getName());
        assertEquals("updated@email.com", updated.getEmail());
        assertEquals("UpdatedPassword@123", updated.getPassword());
        verify(repository).findByIdExternalUuid(associateId);
        verify(repository).existsEmail("updated@email.com");
        verify(repository).save(any(AssociateEntity.class));
    }

    @Test
    @Order(7)
    void givenSameEmailWhenUpdateThenNotValidateDuplicate() {
        AssociateEntity updateData = AssociateEntity.builder()
                .name("Updated Name")
                .email("ana@email.com")
                .password("UpdatedPassword@123")
                .documentNumber(DocumentUtils.generateCpf())
                .build();

        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(repository.save(any(AssociateEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AssociateEntity updated = service.update(associateId, updateData);

        assertNotNull(updated);
        assertEquals("Updated Name", updated.getName());
        assertEquals("ana@email.com", updated.getEmail());
        verify(repository).findByIdExternalUuid(associateId);
        verify(repository).save(any(AssociateEntity.class));
    }

    @Test
    @Order(8)
    void givenExistingEmailWhenUpdateThenThrowBusinessException() {
        AssociateEntity updateData = AssociateEntity.builder()
                .name("Updated Name")
                .email("existing@email.com")
                .password("UpdatedPassword@123")
                .documentNumber(DocumentUtils.generateCpf())
                .build();

        AssociateDuplicateCheck duplicateCheck = () -> 1L;
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(repository.existsEmail("existing@email.com")).thenReturn(duplicateCheck);

        BusinessException exception = assertThrows(BusinessException.class, () -> service.update(associateId, updateData));

        assertEquals("Associate with this email already exists", exception.getMessage());
        verify(repository).findByIdExternalUuid(associateId);
        verify(repository).existsEmail("existing@email.com");
    }

    @Test
    @Order(9)
    void givenAssociateExistsWhenDeleteThenSuccess() {
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));

        service.delete(associateId);

        verify(repository).findByIdExternalUuid(associateId);
        verify(repository).delete(associateEntity);
        verify(repository).flush();
    }

    @Test
    @Order(10)
    void givenAssociateNotFoundWhenDeleteThenThrow() {
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.empty());

        AssociateNotFoundException ex = assertThrows(AssociateNotFoundException.class, () -> service.delete(associateId));

        assertEquals("Associate not found with ID: " + associateId, ex.getMessage());
        verify(repository).findByIdExternalUuid(associateId);
    }

    @Test
    @Order(11)
    void givenAssociateInUseWhenDeleteThenThrowEntityInUseException() {
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        doThrow(new DataIntegrityViolationException("Foreign key constraint"))
                .when(repository).delete(associateEntity);

        EntityInUseException ex = assertThrows(EntityInUseException.class, () -> service.delete(associateId));

        assertEquals("Cannot delete associate because it is in use", ex.getMessage());
        verify(repository).findByIdExternalUuid(associateId);
        verify(repository).delete(associateEntity);
    }

    @Test
    @Order(12)
    void givenNoFiltersWhenFindAllThenReturnAllAssociates() {
        AssociateEntity associate2 = AssociateEntity.builder()
                .id(2L)
                .idExternalUuid(UUID.fromString("44444444-4444-4444-8444-444444444444"))
                .name("João Silva")
                .email("joao@email.com")
                .password("123456")
                .documentNumber(DocumentUtils.generateCpf())
                .build();

        List<AssociateEntity> associates = List.of(associateEntity, associate2);
        Page<AssociateEntity> page = new PageImpl<>(associates);

        AssociateFilter filter = AssociateFilter.builder().build();
        when(repository.findAll(any(AssociateSpec.class), any(Pageable.class)))
                .thenReturn(page);

        Page<AssociateEntity> result = service.findAll(filter, Pageable.unpaged());

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        verify(repository).findAll(any(AssociateSpec.class), any(Pageable.class));
    }

    @Test
    @Order(13)
    void givenNameFilterWhenFindAllThenReturnFilteredAssociates() {
        List<AssociateEntity> associates = List.of(associateEntity);
        Page<AssociateEntity> page = new PageImpl<>(associates);

        AssociateFilter filter = AssociateFilter.builder()
                .name("Ana")
                .build();

        when(repository.findAll(any(AssociateSpec.class), any(Pageable.class)))
                .thenReturn(page);

        Page<AssociateEntity> result = service.findAll(filter, Pageable.unpaged());

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(repository).findAll(any(AssociateSpec.class), any(Pageable.class));
    }

    @Test
    @Order(14)
    void givenMultipleFiltersWhenFindAllThenReturnFilteredAssociates() {
        List<AssociateEntity> associates = List.of(associateEntity);
        Page<AssociateEntity> page = new PageImpl<>(associates);

        AssociateFilter filter = AssociateFilter.builder()
                .associateId(associateId)
                .name("Ana")
                .email("ana@email.com")
                .documentNumber(DocumentUtils.generateCpf())
                .build();

        when(repository.findAll(any(AssociateSpec.class), any(Pageable.class)))
                .thenReturn(page);

        Page<AssociateEntity> result = service.findAll(filter, Pageable.unpaged());

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(repository).findAll(any(AssociateSpec.class), any(Pageable.class));
    }

    @Test
    @Order(15)
    void givenAssociateAndRoleExistWhenAddRoleThenAssignRole() {
        UUID roleId = UUID.randomUUID();
        RoleEntity role = RoleEntity.builder()
                .id(2L)
                .idExternalUuid(roleId)
                .description("Administrator")
                .authority("ROLE_ADMIN")
                .build();
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(roleService.findById(roleId)).thenReturn(role);
        when(repository.save(associateEntity)).thenReturn(associateEntity);

        service.addRole(associateId, roleId);

        assertEquals(Set.of(role), associateEntity.getRoles());
        verify(repository).findByIdExternalUuid(associateId);
        verify(roleService).findById(roleId);
        verify(repository).save(associateEntity);
    }

    @Test
    @Order(16)
    void givenAssociateAlreadyHasRoleWhenAddRoleThenDoNotDuplicateRole() {
        UUID roleId = UUID.randomUUID();
        RoleEntity role = RoleEntity.builder()
                .id(2L)
                .idExternalUuid(roleId)
                .description("Administrator")
                .authority("ROLE_ADMIN")
                .build();
        associateEntity.getRoles().add(role);
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(roleService.findById(roleId)).thenReturn(role);
        when(repository.save(associateEntity)).thenReturn(associateEntity);

        service.addRole(associateId, roleId);

        assertEquals(1, associateEntity.getRoles().stream()
                .filter(assignedRole -> roleId.equals(assignedRole.getIdExternalUuid()))
                .count());
        verify(repository).save(associateEntity);
    }

    @Test
    @Order(17)
    void givenAssociateDoesNotExistWhenAddRoleThenThrowAssociateNotFoundException() {
        UUID roleId = UUID.randomUUID();
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.empty());

        AssociateNotFoundException exception = assertThrows(
                AssociateNotFoundException.class,
                () -> service.addRole(associateId, roleId)
        );

        assertEquals("Associate not found with ID: " + associateId, exception.getMessage());
        verify(roleService, never()).findById(roleId);
        verify(repository, never()).save(any(AssociateEntity.class));
    }

    @Test
    @Order(18)
    void givenRoleDoesNotExistWhenAddRoleThenThrowRoleNotFoundException() {
        UUID roleId = UUID.randomUUID();
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(roleService.findById(roleId)).thenThrow(new RoleNotFoundException(roleId));

        assertThrows(RoleNotFoundException.class, () -> service.addRole(associateId, roleId));

        verify(repository).findByIdExternalUuid(associateId);
        verify(roleService).findById(roleId);
        verify(repository, never()).save(any(AssociateEntity.class));
    }

    @Test
    @Order(19)
    void givenAssociateHasRoleWhenRemoveRoleThenRemoveRole() {
        UUID roleId = UUID.randomUUID();
        RoleEntity role = RoleEntity.builder()
                .id(2L)
                .idExternalUuid(roleId)
                .description("Administrator")
                .authority("ROLE_ADMIN")
                .build();
        RoleEntity anotherRole = RoleEntity.builder()
                .id(3L)
                .idExternalUuid(UUID.randomUUID())
                .description("Moderator")
                .authority("ROLE_MODERATOR")
                .build();
        associateEntity.getRoles().addAll(Set.of(role, anotherRole));
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(roleService.findById(roleId)).thenReturn(role);
        when(repository.save(associateEntity)).thenReturn(associateEntity);

        service.removeRole(associateId, roleId);

        assertEquals(0, associateEntity.getRoles().stream()
                .filter(assignedRole -> roleId.equals(assignedRole.getIdExternalUuid()))
                .count());
        assertEquals(Set.of(anotherRole), associateEntity.getRoles());
        verify(repository).findByIdExternalUuid(associateId);
        verify(roleService).findById(roleId);
        verify(repository).save(associateEntity);
    }

    @Test
    @Order(20)
    void givenAssociateHasOnlyRoleWhenRemoveRoleThenThrowBusinessException() {
        UUID roleId = UUID.randomUUID();
        RoleEntity role = RoleEntity.builder()
                .id(2L)
                .idExternalUuid(roleId)
                .description("Associate")
                .authority("ROLE_ASSOCIATE")
                .build();
        associateEntity.getRoles().add(role);
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(roleService.findById(roleId)).thenReturn(role);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.removeRole(associateId, roleId)
        );

        assertEquals("Associate must have at least one role", exception.getMessage());
        assertEquals(Set.of(role), associateEntity.getRoles());
        verify(repository, never()).save(any(AssociateEntity.class));
    }

    @Test
    @Order(21)
    void givenAssociateDoesNotHaveRoleWhenRemoveRoleThenSucceedWithoutRole() {
        UUID roleId = UUID.randomUUID();
        RoleEntity role = RoleEntity.builder()
                .id(2L)
                .idExternalUuid(roleId)
                .description("Administrator")
                .authority("ROLE_ADMIN")
                .build();
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(roleService.findById(roleId)).thenReturn(role);
        when(repository.save(associateEntity)).thenReturn(associateEntity);

        service.removeRole(associateId, roleId);

        assertEquals(0, associateEntity.getRoles().size());
        verify(roleService).findById(roleId);
        verify(repository).save(associateEntity);
    }

    @Test
    @Order(22)
    void givenRoleDoesNotExistWhenRemoveRoleThenThrowRoleNotFoundException() {
        UUID roleId = UUID.randomUUID();
        when(repository.findByIdExternalUuid(associateId)).thenReturn(Optional.of(associateEntity));
        when(roleService.findById(roleId)).thenThrow(new RoleNotFoundException(roleId));

        assertThrows(RoleNotFoundException.class, () -> service.removeRole(associateId, roleId));

        verify(repository).findByIdExternalUuid(associateId);
        verify(roleService).findById(roleId);
        verify(repository, never()).save(any(AssociateEntity.class));
    }

    @Test
    @Order(23)
    void givenAssociateHasRoleWhenFindRoleThenReturnRole() {
        UUID roleId = UUID.fromString("55555555-5555-4555-8555-555555555555");
        RoleEntity role = RoleEntity.builder()
                .id(2L)
                .idExternalUuid(roleId)
                .description("Administrator")
                .authority("ROLE_ADMIN")
                .build();
        when(repository.findRoleByAssociateIdAndRoleId(associateId, roleId))
                .thenReturn(Optional.of(role));

        RoleEntity found = service.findRole(associateId, roleId);

        assertEquals(role, found);
        verify(repository).findRoleByAssociateIdAndRoleId(associateId, roleId);
    }

    @Test
    @Order(24)
    void givenAssociateDoesNotHaveRoleWhenFindRoleThenThrowRoleNotFoundException() {
        UUID roleId = UUID.fromString("55555555-5555-4555-8555-555555555555");
        when(repository.findRoleByAssociateIdAndRoleId(associateId, roleId))
                .thenReturn(Optional.empty());

        RoleNotFoundException exception = assertThrows(
                RoleNotFoundException.class,
                () -> service.findRole(associateId, roleId)
        );

        assertEquals("Role not found with ID: " + roleId, exception.getMessage());
        verify(repository).findRoleByAssociateIdAndRoleId(associateId, roleId);
    }
}
