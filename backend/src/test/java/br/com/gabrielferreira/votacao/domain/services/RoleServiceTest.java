package br.com.gabrielferreira.votacao.domain.services;

import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.exceptions.RoleNotFoundException;
import br.com.gabrielferreira.votacao.domain.repositories.RoleRepository;
import br.com.gabrielferreira.votacao.domain.specs.RoleSpec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Unit tests for RoleService")
@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @InjectMocks
    private RoleService service;

    @Mock
    private RoleRepository repository;

    @Test
    void givenRoleExistsWhenFindByAuthorityThenReturnRole() {
        String authority = "ROLE_ASSOCIATE";
        RoleEntity role = RoleEntity.builder()
                .id(1L)
                .description("Associate")
                .authority(authority)
                .build();
        when(repository.findByAuthority(authority)).thenReturn(Optional.of(role));

        RoleEntity foundRole = service.findByAuthority(authority);

        assertSame(role, foundRole);
        assertEquals(authority, foundRole.getAuthority());
        verify(repository).findByAuthority(authority);
    }

    @Test
    void givenRoleDoesNotExistWhenFindByAuthorityThenThrowRoleNotFoundException() {
        String authority = "ROLE_UNKNOWN";
        when(repository.findByAuthority(authority)).thenReturn(Optional.empty());

        RoleNotFoundException exception = assertThrows(
                RoleNotFoundException.class,
                () -> service.findByAuthority(authority)
        );

        assertEquals("Role not found with authority: " + authority, exception.getMessage());
        verify(repository).findByAuthority(authority);
    }

    @Test
    void givenRoleExistsWhenFindByIdThenReturnRole() {
        UUID id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        RoleEntity role = RoleEntity.builder()
                .idExternalUuid(id)
                .description("Associate")
                .authority("ROLE_ASSOCIATE")
                .build();
        when(repository.findByIdExternalUuid(id)).thenReturn(Optional.of(role));

        RoleEntity foundRole = service.findById(id);

        assertSame(role, foundRole);
        assertEquals(id, foundRole.getIdExternalUuid());
        verify(repository).findByIdExternalUuid(id);
    }

    @Test
    void givenRoleDoesNotExistWhenFindByIdThenThrowRoleNotFoundException() {
        UUID id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        when(repository.findByIdExternalUuid(id)).thenReturn(Optional.empty());

        RoleNotFoundException exception = assertThrows(
                RoleNotFoundException.class,
                () -> service.findById(id)
        );

        assertEquals("Role not found with ID: " + id, exception.getMessage());
        verify(repository).findByIdExternalUuid(id);
    }

    @Test
    void whenFindAllThenReturnRolesOrderedByAuthority() {
        List<RoleEntity> roles = List.of(
                RoleEntity.builder().authority("ROLE_ADMIN").build(),
                RoleEntity.builder().authority("ROLE_ASSOCIATE").build()
        );
        when(repository.findAllByOrderByAuthorityAsc()).thenReturn(roles);

        List<RoleEntity> foundRoles = service.findAll();

        assertSame(roles, foundRoles);
        verify(repository).findAllByOrderByAuthorityAsc();
    }

    @Test
    void givenFiltersAndPageableWhenFindRolesByAssociateIdThenReturnPagedRoles() {
        UUID associateId = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();
        String description = "associate";
        String authority = "ROLE_ASSOCIATE";
        Pageable pageable = PageRequest.of(1, 5, Sort.by("authority").ascending());
        RoleEntity role = RoleEntity.builder()
                .idExternalUuid(roleId)
                .description("Associate")
                .authority(authority)
                .build();
        Page<RoleEntity> expectedPage = new PageImpl<>(List.of(role), pageable, 6);
        when(repository.findAll(any(RoleSpec.class), eq(pageable))).thenReturn(expectedPage);

        Page<RoleEntity> result = service.findRolesByAssociateId(
                associateId,
                roleId,
                description,
                authority,
                pageable
        );

        assertSame(expectedPage, result);
        assertEquals(6, result.getTotalElements());
        verify(repository).findAll(any(RoleSpec.class), any(Pageable.class));
    }

    @Test
    void givenOptionalFiltersAreNullWhenFindRolesByAssociateIdThenUseRoleSpecification() {
        UUID associateId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 5);
        Page<RoleEntity> expectedPage = Page.empty(pageable);
        when(repository.findAll(any(RoleSpec.class), eq(pageable))).thenReturn(expectedPage);

        Page<RoleEntity> result = service.findRolesByAssociateId(
                associateId,
                null,
                null,
                null,
                pageable
        );

        assertSame(expectedPage, result);
        assertEquals(0, result.getTotalElements());
        verify(repository).findAll(any(RoleSpec.class), any(Pageable.class));
    }
}
