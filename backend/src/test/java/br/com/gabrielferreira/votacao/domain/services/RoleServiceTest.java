package br.com.gabrielferreira.votacao.domain.services;

import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.exceptions.RoleNotFoundException;
import br.com.gabrielferreira.votacao.domain.repositories.RoleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
}
