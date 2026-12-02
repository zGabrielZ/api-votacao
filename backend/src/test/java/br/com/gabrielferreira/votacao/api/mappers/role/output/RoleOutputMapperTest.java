package br.com.gabrielferreira.votacao.api.mappers.role.output;

import br.com.gabrielferreira.votacao.api.dtos.output.RoleOutputDTO;
import br.com.gabrielferreira.votacao.api.dtos.output.page.PageResponse;
import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("Tests for RoleOutputMapper")
class RoleOutputMapperTest {

    private final RoleOutputMapper mapper = RoleOutputMapper.INSTANCE;

    @Test
    void givenRoleEntityWhenToDtoThenReturnRoleOutputDTO() {
        UUID externalId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        RoleEntity entity = RoleEntity.builder()
                .id(1L)
                .idExternalUuid(externalId)
                .description("Associate")
                .authority("ROLE_ASSOCIATE")
                .build();

        RoleOutputDTO dto = mapper.toRoleOutputDTO(entity);

        assertNotNull(dto);
        assertEquals(externalId, dto.id());
        assertEquals(entity.getDescription(), dto.description());
        assertEquals(entity.getAuthority(), dto.authority());
    }

    @Test
    void givenRoleEntitiesWhenToDtoListThenReturnRoleOutputDTOList() {
        RoleEntity adminRole = RoleEntity.builder()
                .idExternalUuid(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"))
                .description("Administrator")
                .authority("ROLE_ADMIN")
                .build();
        RoleEntity associateRole = RoleEntity.builder()
                .idExternalUuid(UUID.fromString("223e4567-e89b-12d3-a456-426614174000"))
                .description("Associate")
                .authority("ROLE_ASSOCIATE")
                .build();

        List<RoleOutputDTO> dtos = mapper.toRoleOutputDTOList(List.of(adminRole, associateRole));

        assertNotNull(dtos);
        assertEquals(2, dtos.size());
        assertEquals(adminRole.getIdExternalUuid(), dtos.get(0).id());
        assertEquals(adminRole.getDescription(), dtos.get(0).description());
        assertEquals(adminRole.getAuthority(), dtos.get(0).authority());
        assertEquals(associateRole.getIdExternalUuid(), dtos.get(1).id());
        assertEquals(associateRole.getDescription(), dtos.get(1).description());
        assertEquals(associateRole.getAuthority(), dtos.get(1).authority());
    }

    @Test
    void givenNonEmptyPageWhenToPageDtoThenReturnMappedPageResponse() {
        RoleEntity adminRole = RoleEntity.builder()
                .idExternalUuid(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"))
                .description("Administrator")
                .authority("ROLE_ADMIN")
                .build();
        RoleEntity associateRole = RoleEntity.builder()
                .idExternalUuid(UUID.fromString("223e4567-e89b-12d3-a456-426614174000"))
                .description("Associate")
                .authority("ROLE_ASSOCIATE")
                .build();
        Page<RoleEntity> page = new PageImpl<>(
                List.of(adminRole, associateRole),
                PageRequest.of(1, 5),
                7
        );

        PageResponse<RoleOutputDTO> response = mapper.toPageDto(page);

        assertNotNull(response);
        assertEquals(2, response.getContent().size());
        assertEquals(adminRole.getIdExternalUuid(), response.getContent().get(0).id());
        assertEquals(adminRole.getDescription(), response.getContent().get(0).description());
        assertEquals(adminRole.getAuthority(), response.getContent().get(0).authority());
        assertEquals(associateRole.getIdExternalUuid(), response.getContent().get(1).id());
        assertEquals(associateRole.getDescription(), response.getContent().get(1).description());
        assertEquals(associateRole.getAuthority(), response.getContent().get(1).authority());
        assertEquals(5L, response.getSize());
        assertEquals(7L, response.getTotalElements());
        assertEquals(2L, response.getTotalPages());
        assertEquals(1L, response.getNumber());
    }

    @Test
    void givenEmptyPageWhenToPageDtoThenReturnEmptyContentAndPageMetadata() {
        Page<RoleEntity> page = new PageImpl<>(List.of(), PageRequest.of(2, 5), 0);

        PageResponse<RoleOutputDTO> response = mapper.toPageDto(page);

        assertNotNull(response);
        assertNotNull(response.getContent());
        assertEquals(0, response.getContent().size());
        assertEquals(5L, response.getSize());
        assertEquals(0L, response.getTotalElements());
        assertEquals(0L, response.getTotalPages());
        assertEquals(2L, response.getNumber());
    }
}
